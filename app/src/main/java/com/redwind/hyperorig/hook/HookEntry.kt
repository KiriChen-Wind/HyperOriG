package com.redwind.hyperorig.hook

import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.RequiresApi
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import com.redwind.hyperorig.config.ConfigManager

class HookEntry : XposedModule() {
    private val TAG = "HyperOriG-HookEntry"
    private val configListeners = mutableListOf<SharedPreferences.OnSharedPreferenceChangeListener>()

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onPackageReady(param: PackageReadyParam) {
        if (!param.isFirstPackage) return

        when (param.packageName) {
            "com.android.systemui" -> {
                loadHook(SystemUIPluginHook, param.classLoader, param.packageName)
                loadHook(SystemUIHeadsetIconHook, param.classLoader, param.packageName)
            }
            "com.android.bluetooth" -> {
                loadHook(HeadsetStateDispatcher, param.classLoader, param.packageName)
                loadHook(BluetoothUpstreamHeadsetHook, param.classLoader, param.packageName)
            }
            "com.milink.service" -> {
                loadHook(MiLinkServiceHook, param.classLoader, param.packageName)
            }
            "com.xiaomi.bluetooth" -> {
                loadHook(MiBluetoothToastHook, param.classLoader, param.packageName)
                loadHook(BluetoothUpstreamHeadsetHook, param.classLoader, param.packageName)
                loadHook(MoreSettingsRedirectHook, param.classLoader, param.packageName)
            }
            "com.android.settings" -> {
                loadHook(SettingsHeadsetHook, param.classLoader, param.packageName)
            }
        }
    }

    private fun loadHook(hook: HookContext, classLoader: ClassLoader, packageName: String) {
        Log.module = this
        hook.module = this
        hook.appClassLoader = classLoader
        hook.packageName = packageName
        try {
            hook.prefs = getRemotePreferences("hyperorig_settings")
            Log.d(TAG, "loadHook package=$packageName hook=${hook.javaClass.simpleName}")
            ConfigManager.init(hook.prefs)
            val configListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
                if (key == ConfigManager.PREF_KEY_CONFIG_JSON) {
                    ConfigManager.refreshFromPrefs(sharedPreferences)
                }
            }
            configListeners.add(configListener)
            hook.prefs.registerOnSharedPreferenceChangeListener(configListener)
            hook.onHook()
        } catch (error: Throwable) {
            log(android.util.Log.ERROR, TAG, "Failed to initialize $packageName/${hook.javaClass.simpleName}", error)
        }
    }
}
