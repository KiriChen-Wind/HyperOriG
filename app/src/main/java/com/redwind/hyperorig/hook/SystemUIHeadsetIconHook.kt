package com.redwind.hyperorig.hook

import android.annotation.SuppressLint
import android.app.StatusBarManager
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.redwind.hyperorig.utils.SystemApisUtils.setIconVisibility

/** Own the icon in SystemUI so its initialization/restart cannot erase Bluetooth's state. */
@SuppressLint("MissingPermission")
object SystemUIHeadsetIconHook : HookContext() {
    private const val TAG = "HyperOriG-HeadsetIcon"
    private const val SLOT = "wireless_headset"
    private var registered = false
    private var iconOwned = false
    private val connectedAddresses = mutableSetOf<String>()
    private var stateGeneration = 0

    override fun onHook() {
        hookAfter(findMethod("com.android.systemui.statusbar.phone.CentralSurfacesImpl", "start")) {
            val context = getObjectField(instance, "mContext") as? Context ?: return@hookAfter
            if (!registered) {
                context.registerReceiver(object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) {
                        val device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                            ?: return
                        if (device.address !in connectedAddresses && !HeadsetStateDispatcher.isOriGPod(device)) return
                        when (intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)) {
                            BluetoothProfile.STATE_CONNECTED -> connectedAddresses.add(device.address)
                            BluetoothProfile.STATE_DISCONNECTED, BluetoothProfile.STATE_DISCONNECTING ->
                                connectedAddresses.remove(device.address)
                            else -> return
                        }
                        stateGeneration++
                        updateIcon(context)
                    }
                }, IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED), Context.RECEIVER_EXPORTED)
                registered = true
            }
            // Also restore the icon when SystemUI starts while the headset is already connected.
            val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return@hookAfter
            val generation = stateGeneration
            adapter.getProfileProxy(context, object : BluetoothProfile.ServiceListener {
                override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                    try {
                        if (generation == stateGeneration) {
                            connectedAddresses.clear()
                            proxy.connectedDevices.filter { HeadsetStateDispatcher.isOriGPod(it) }
                                .forEach { connectedAddresses.add(it.address) }
                        }
                        updateIcon(context)
                    } catch (error: Exception) {
                        Log.e(TAG, "Could not restore headset icon", error)
                    } finally {
                        adapter.closeProfileProxy(profile, proxy)
                    }
                }
                override fun onServiceDisconnected(profile: Int) = Unit
            }, BluetoothProfile.A2DP)
        }
    }

    private fun updateIcon(context: Context) {
        runCatching {
            val manager = context.getSystemService(StatusBarManager::class.java) ?: return
            // Only supply the drawable when our headset is connected; preserve other device slots.
            if (connectedAddresses.isNotEmpty()) {
                val drawable = context.resources.getIdentifier("stat_sys_wireless_headset", "drawable", context.packageName)
                if (drawable != 0) callMethod(manager, "setIcon", SLOT, drawable, 0, "HyperOriG")
            }
            if (connectedAddresses.isNotEmpty() || iconOwned) {
                manager.setIconVisibility(SLOT, connectedAddresses.isNotEmpty())
                iconOwned = connectedAddresses.isNotEmpty()
            }
        }.onFailure { Log.e(TAG, "Could not update headset icon", it) }
    }
}