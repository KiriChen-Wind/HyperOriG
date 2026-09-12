# Miuix 界面升级

- 采用最新稳定版 Miuix 0.9.3，与本地 WindLab 对齐；截至本次核对，Maven 还发布了 0.9.4-rc01 候选版，本次未采用候选版。
- 组件拆分为 miuix-ui、miuix-preference、miuix-blur；开关、下拉菜单和确认弹窗迁移到对应新版 API，保留原来的行为。
- 参考 WindLab 的 BlurTopBar：页面底色打底、20dp 背景模糊和 85% 底色混合，随主题切换更新。
- 主页（设备列表 / 耳机详情）及设置页分别持有标题栏滚动状态和背景捕获层；主页仅使用一个捕获层，避免 AnimatedContent 过渡中的多个页面争用模糊源。
- 列表使用内容内边距为标题栏留位，而不是把列表整体下移。内容可滚到透明标题栏背后，产生真实背景模糊。
- 三个列表均使用 overScrollVertical → nestedScroll 的顺序，并将 overscrollEffect 设为 null，避免系统拉伸与 Miuix 回弹叠加。弹窗等内置滚动组件由新版 MiuixTheme 提供 MiuixOverscrollFactory。
- 设备列表的下拉刷新传入同一个标题栏滚动状态和内边距，保留搜索刷新。
- 构建工具对齐 WindLab：AGP 9.3.1、Gradle 9.5.0、Kotlin 2.4.0、Compose BOM 2026.05.01；compile SDK 37，最低 Android 15 与 target SDK 36 保持不变。旧 LSPosed 签名/资源插件继续使用 legacy DSL，因此构建中存在 AGP 弃用提示。

验证命令：`gradlew.bat :app:assembleDebug :app:assembleRelease :app:lintDebug`。

本机没有已配置的 Android 模拟器或已连接设备，未验证真机动画和 GPU 模糊效果。真机需要检查：设备列表刷新、详情与设置页上下回弹、标题收缩/展开、滚入标题栏后的模糊、深浅色切换，以及重启确认弹窗的取消和继续。

参考：
- https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.3
- https://compose-miuix-ui.github.io/miuix/guide/utils
- D:/Repository/WindLab/app/src/main/java/com/redwind/lab/ui/components/BlurTopBar.kt
配色修正：页面与模糊底色使用 Miuix 的 surface（浅色为浅灰、深色为黑色），Card 保留 surfaceContainer（浅色白色、深色深灰）。不可将整页底色设为 background，它与卡片底色相同，会导致卡片边界消失。

后续源码修正：空设备页内容限制为一屏；重启作用域卡片位于主题下方，卡片间距统一为 12dp；重启结果在 10 秒后或离开设置页后清除。后续修改未重新打包或运行 lint，待 Android Studio / 真机验证。
