package com.redwind.hyperorig.hook

import android.content.Context

object SystemUIPluginHook : HookContext() {
    private val initializedLoaders = mutableSetOf<ClassLoader>()

    override fun onHook() {
        // OS4 invokes plugin callbacks inside loadPlugin. Install before those callbacks,
        // otherwise MainPanelController.onCreate can run before our hook exists.
        runCatching {
            hookAfter(findMethod("com.android.systemui.shared.plugins.PluginInstance\$PluginFactory", "createPluginContext")) {
                val context = result as? Context ?: return@hookAfter
                if (context.packageName == "miui.systemui.plugin") initialize(context.classLoader)
            }
        }.onFailure { Log.i("HyperOriG", "Early plugin context hook unavailable; using loadPlugin fallback") }

        hookAfter(findMethod("com.android.systemui.shared.plugins.PluginInstance", "loadPlugin")) {
            runCatching {
                val pkgName = runCatching { callMethod(instance, "getPackageName") }
                    .getOrElse { callMethod(instance, "getPackage") } as? String
                if (pkgName != "miui.systemui.plugin") return@runCatching
                val loader = runCatching {
                    val data = getObjectField(instance, "pluginData")
                    (getObjectField(data, "context") as Context).classLoader
                }.getOrElse {
                    val factory = getObjectField(instance, "mPluginFactory")
                    callMethod(getObjectField(factory, "mClassLoaderFactory"), "get") as ClassLoader
                }
                initialize(loader)
            }.onFailure { Log.e("HyperOriG", "Could not initialize SystemUI plugin hook", it) }
        }
    }

    private fun initialize(loader: ClassLoader) = synchronized(initializedLoaders) {
        if (loader in initializedLoaders) return@synchronized
        DeviceCardHook.module = module
        DeviceCardHook.appClassLoader = loader
        DeviceCardHook.packageName = packageName
        DeviceCardHook.prefs = prefs
        DeviceCardHook.onHook()
        initializedLoaders.add(loader)
        Log.i("HyperOriG", "Device card hook installed in plugin classloader")
    }
}