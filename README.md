为 NickHCK YuanDao OriG in 耳机接入 Xiaomi HyperOS 的 LSPosed 模块。

### 系统要求

- 接入模式：面向 **Xiaomi HyperOS 3 / 4**，使用现代 **LSPosed API 101 / 102**（编译及 target API 为 102，保留最低 API 101；真机兼容性待验证）
- 独立模式：任意 Android 15+ 设备（未经过测试）

### 引用以下项目

- HyperPods https://github.com/Art-Chen/HyperPods
- OppoPods https://github.com/Leaf-lsgtky/OppoPods
- OppoPods-Enhanced https://github.com/1812z/OppoPods
- NiceHCK Controller https://github.com/ZaeXT/NiceHCK_Controller
- Miuix https://github.com/compose-miuix-ui/miuix
- LibXposed API https://github.com/libxposed/api

### HyperOS 4 适配版

- 修复 SystemUI 插件加载器及首次初始化时机，恢复控制中心耳机卡片 Hook。
- 在 SystemUI 内跟踪 A2DP 连接并恢复耳机图标，处理 SystemUI 重启后的状态恢复。
- 蓝牙扩展 Application 初始化后注册焦点通知/灵动岛接收器，兼容多个通知构造入口。
- 从真实方法签名解析原生灵动岛请求类型，修复左右耳电量和佩戴状态字段。
- 设置新增“一键重启作用域”，需 Root 授权；只结束五个作用域的进程及其子进程，不 force-stop 包。系统服务由系统恢复，设置等按需进程下次打开时重新加载。
- API 102 使用现代接口，不调用 legacy Xposed API；本模块含长期运行的线程和接收器，未启用热重载，更新后需要重启作用域。

参考：[HyperPods os4-dev](https://github.com/Mo-SeTian/HyperPods/tree/os4-dev)。详细 APK 核对、验证结果及真机测试步骤见 [适配说明](docs/hyperos4-compatibility.md)。