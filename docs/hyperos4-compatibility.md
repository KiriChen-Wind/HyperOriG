# HyperOS 4 / LSPosed API 102 适配记录

版本：2.0.2-alpha-os4（260912）。这是基于所提供 APK 的源码适配版本，未做真机显示与 Root 重启测试。

## 依据

- HyperPods os4-dev：`a620af1b6ce08ba8ad23d87a069293da23d5899d`。
- libxposed API 官方源码：`79b75b49255a257d38f67bce2e928649dc2fc6c9`；Maven 正式发布版本 `io.github.libxposed:api:102.0.0`。
- API 102 官方明确禁止目标 102 的现代模块调用 legacy Xposed API；当前模块使用现代 hook chain。
- `onPackageReady` 提供实际应用类加载器，发生在 Application 创建前；最低 API 保留 101。未使用 102 专属热重载接口，不宣称已在 API 101 真机回归。

## APK 核对

| APK | 已核对的接口 / 变化 |
| --- | --- |
| 系统界面 17.03.260226.r | `PluginInstance.getPackageName()`、`pluginData.context`；`PluginFactory.createPluginContext()` 在插件回调前执行；`CentralSurfacesImpl.start()` 初始化并隐藏 `wireless_headset` |
| 系统界面组件 18.2.2.2.0 | `MainPanelController.onCreate()`、`exitOrHide()`、`DeviceInfoWrapper.performClicked(Context)`、`getDeviceInfo()` 均存在 |
| Bluetooth Extension 17 | `MiuiApplication.onCreate()`；`MiuiBluetoothNotification` 有 `(Context, Looper)` 和 `(Looper, BluetoothHeadsetService)` 两种构造；`updateParameters` 请求类型为内部类 `c`，原始字段为 `b/c/d/e` |
| 蓝牙 17 | `A2dpService.handleConnectionStateChanged(BluetoothDevice, int, int)`、`mHandler` 保持存在 |
| 设置 17 | `HeadsetIDConstants.checkSupport(String)` 保持存在 |
| 设备互联 18.1.2.2.2608192125 | `AncBatteryController` 的 `getDeviceId`、`getAncState`、`getBatteryLevelCache`、`getHeadsetPropertyBlock`、`setAncStateBlock` 保持存在 |

JADX 对部分无关类报告反编译错误；以上列出的目标签名和关键实现可读取。没有据此宣称全部系统逻辑已验证。

## 修复要点

插件初始化优先在 Context 创建完成时安装 Hook，避免 `loadPlugin` 内已经调用面板初始化后才安装。按插件类加载器去重，并保留旧插件字段的回退路径。SystemUI 根据 A2DP 实际连接状态管理本模块耳机图标，启动时查询已有连接。

焦点通知与模块灵动岛共用的接收器改在蓝牙 Application 创建后注册，并保留所有通知构造函数的回退入口。解包跨进程 BatteryParams 前设置模块类加载器。原生灵动岛请求类通过方法参数发现，验证字段类型后安装补丁。模块灵动岛刷新时撤销旧取消任务，断开时清理通知缓存。

各 Hook 初始化互相隔离；回调自身失败会记录日志并保留宿主返回值 / 执行原始方法。原始方法的异常不会被重复执行或吞掉。

## 一键重启作用域

设置页使用与其他设置项一致的可点击卡片。点击后弹出对话框，说明 Root 和短暂断连影响；选择“继续”才执行，取消或关闭对话框不执行。执行期间阻止重复点击，结果显示在卡片摘要中。后台任务不依赖设置页生命周期，30 秒超时，显示成功、部分失败、无进程、授权/执行失败或超时。

固定匹配以下进程名及 `包名:子进程`，不使用模糊匹配或 `am force-stop`：

- com.android.bluetooth
- com.xiaomi.bluetooth
- com.milink.service
- com.android.settings
- com.android.systemui（包含所加载的 miui.systemui.plugin）

“成功”表示发出了进程结束信号，不代表已经确认所有进程重新启动或 Hook 生效。持久系统服务由 Android 恢复；其他进程按需启动。重启中即使收到耳机断连广播，模块设置页也保持打开。

## 验证

- `gradlew.bat :app:assembleDebug :app:lintDebug :app:assembleRelease`
- `bash tests/restart_scope_test.sh`：使用模拟 id/ps/kill，覆盖目标及子进程、相似包名隔离、无效 PID、PID 1、拒绝 Root、空进程、部分 kill 失败、ps 失败；不会实际终止任何进程。
- `apksigner verify --verbose app/build/outputs/apk/release/app-release.apk`
- 本地 `adb devices` 无已连接设备；未自动安装 APK 或执行手机进程重启。

## 真机验收

1. 安装适配版，确认 LSPosed 已启用模块及五个作用域。首次使用设置页重启功能时允许 Root 请求。
2. 点击“一键重启作用域”，检查状态结果，等蓝牙恢复后重新连接耳机。
3. 检查状态栏耳机图标、控制中心设备卡片及点击跳转。保持连接重启 SystemUI 后检查图标恢复。
4. 分别检查焦点通知和灵动岛的系统模式/模块模式；核对左右耳电量、单耳断开、降噪按钮及断开按钮。
5. 连续触发模块灵动岛，确认旧延时任务不会提前取消新通知；断开后通知消失且后续 ANC 广播不复活旧通知。
6. 测试 Root 拒绝、重复点击和授权超时；确认不退出模块设置页、不影响无关应用进程。
7. 如有异常，导出 LSPosed 中 HyperOriG 日志，并注明使用的灵动岛模式与 APK 版本。