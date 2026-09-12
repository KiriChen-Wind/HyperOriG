package com.redwind.hyperorig.utils

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.Icon
import android.os.Handler
import android.os.Looper
import com.xzakota.hyper.notification.focus.FocusNotification
import com.redwind.hyperorig.R
import com.redwind.hyperorig.hook.Log
import com.redwind.hyperorig.utils.miuiStrongToast.data.BatteryParams

@SuppressLint("WrongConstant")
object FocusIslandUtil {
    private const val TAG = "HyperOriG-FocusIsland"
    private const val CHANNEL_ID = "hyperorig_focus_island"
    private const val CHANNEL_NAME = "HyperOriG Battery"
    private const val NOTIFICATION_ID = 10086
    private const val MODULE_PACKAGE = "com.redwind.hyperorig"
    private const val DISMISS_DELAY_MS = 4000L

    private val handler = Handler(Looper.getMainLooper())
    private var pendingDismiss: Runnable? = null

    fun cancel(context: Context) {
        pendingDismiss?.let(handler::removeCallbacks)
        pendingDismiss = null
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
    }

    // Called inside the Bluetooth host; its permission is checked below, not the module manifest.
    @SuppressLint("NotificationPermission")
    fun showBatteryIsland(context: Context, batteryParams: BatteryParams): Boolean {
        try {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "Notification permission denied for ${context.packageName}")
                return false
            }
            val leftConnected = batteryParams.left?.isConnected == true
            val rightConnected = batteryParams.right?.isConnected == true

            if (!leftConnected && !rightConnected) return false

            val leftText = if (leftConnected) "${batteryParams.left!!.battery}" else "-"
            val rightText = if (rightConnected) "${batteryParams.right!!.battery}" else "-"

            val moduleContext = context.createPackageContext(
                MODULE_PACKAGE, Context.CONTEXT_IGNORE_SECURITY
            )
            val leftBitmap = BitmapFactory.decodeResource(moduleContext.resources, R.drawable.img_left)
            val rightBitmap = BitmapFactory.decodeResource(moduleContext.resources, R.drawable.img_right)

            if (leftBitmap == null || rightBitmap == null) {
                Log.e(TAG, "Failed to decode earphone icon bitmaps")
                return false
            }

            val leftIcon = Icon.createWithBitmap(leftBitmap)
            val rightIcon = Icon.createWithBitmap(rightBitmap)

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT).apply {
                    setSound(null, null)
                    enableVibration(false)
                    setAllowBubbles(true)
                }
            )

            val contentParts = mutableListOf<String>()
            if (leftConnected) contentParts.add("L: ${batteryParams.left!!.battery}%")
            if (rightConnected) contentParts.add("R: ${batteryParams.right!!.battery}%")
            val contentText = contentParts.joinToString("  ")

            val extras = FocusNotification.buildV3 {
                val picLeft = createPicture("key_pic_left", leftIcon)
                val picRight = createPicture("key_pic_right", rightIcon)

                enableFloat = true
                ticker = "HyperOriG"
                tickerPic = picLeft

                isShowNotification = false
                island {
                    islandProperty = 1
                    bigIslandArea {
                        imageTextInfoLeft {
                            type = 1
                            picInfo {
                                type = 1
                                pic = picLeft
                            }
                            textInfo {
                                title = leftText
                                content = "%"
                            }
                        }
                        imageTextInfoRight {
                            type = 2
                            picInfo {
                                type = 1
                                pic = picRight
                            }
                            textInfo {
                                title = rightText
                                content = "%"
                            }
                        }
                    }
                    shareData {
                        title = "HyperOriG"
                        content = contentText
                        shareContent = contentText
                    }
                }
            } ?: return false

            val notification = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .setContentTitle("HyperOriG")
                .setContentText(contentText)
                .setTicker("HyperOriG")
                .addExtras(extras)
                .build()

            nm.notify(NOTIFICATION_ID, notification)

            pendingDismiss?.let(handler::removeCallbacks)
            pendingDismiss = Runnable {
                try { nm.cancel(NOTIFICATION_ID) } catch (_: Exception) {}
                pendingDismiss = null
            }.also { handler.postDelayed(it, DISMISS_DELAY_MS) }

            Log.d(TAG, "Focus Island shown: L=$leftText% R=$rightText%")
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show Focus Island", e)
            return false
        }
    }
}
