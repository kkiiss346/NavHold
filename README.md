# 横条圈搜 · NavHold

**双击打开 Gemini，长按圈定即搜。** 两个手势都在屏幕底部那条短横线上完成，不用换桌面，也不需要 Root 或 Shizuku。

面向国行 ColorOS 的 Android 快捷工具。它在导航条中央放置一个小型悬浮触摸区，不替换系统导航，也不提供搜索服务本身。

[下载最新版 APK](https://github.com/kkiiss346/NavHold/raw/refs/heads/main/apk/NavHold-1.3.apk) · [安装与设置](#安装与设置) · [权限说明](#权限说明) · [自行构建](#自行构建)

## 怎么用

| 在竖屏解锁状态下 | 效果 |
| --- | --- |
| 双击横条中央 | 打开 Gemini 对话页，不自动发送消息 |
| 按住约 0.65 秒 | 经 MiCTS 唤起 Google 圈定即搜 |
| 点一下 | 不触发快捷操作 |
| 从横条向上滑 | 取消手势识别，保留系统上滑回桌面 |

双击在第二次抬手时才生效，避免把「点一下再上滑」误认成启动 Gemini。两次短按之间最多间隔 330 毫秒。

## 安装与设置

1. 按需安装 [Gemini](https://play.google.com/store/apps/details?id=com.google.android.apps.bard) 和 [MiCTS](https://github.com/parallelcc/MiCTS)。两项快捷操作可以独立使用。
2. 想用圈定即搜，请先从 [Google Play](https://play.google.com/store/apps/details?id=com.google.android.googlequicksearchbox) 更新 Google 应用，将其设为默认数字助理，允许读取屏幕文字和截图。**先单独打开 MiCTS 测试**，确认它能进入圈选界面。
3. 从上方下载链接安装已签名的 APK，或在仓库的 apk 目录中下载。打开「横条圈搜」，允许显示在其他应用上层，返回后点「开启快捷手势」。建议允许通知，方便随时关闭。
4. ColorOS 用户可在「设置 → 应用 → 自启动」中允许横条圈搜自启动，在「应用详情 → 耗电管理」中选择「完全允许后台行为」。这可能增加耗电。

如果系统隐藏了数字助理设置，可在已授权的电脑上执行：

~~~sh
adb shell am start -a android.settings.VOICE_INPUT_SETTINGS
~~~

**v1.3 APK SHA-256**：`F9BE4B5D2E03EF9579BECEDBA65D9522872C9F2DFE8A594C1B4DDBA8E36C13C6`。

## 权限说明

- **悬浮窗**：接收底部中央 346 × 44 像素区域的触摸。横屏会隐藏，锁屏不触发。本应用不申请无障碍、网络、麦克风或截屏权限。Gemini、Google 和 MiCTS 是独立应用，调用后的数据处理由它们负责。
- **前台服务与通知**：保持手势可用。服务被回收后请求系统重建，不保证强制停止或极端省电时仍可使用。
- **开机广播**：仅在之前已开启手势时，开机首次解锁或应用更新后请求恢复服务。
- **可选的 WRITE_SECURE_SETTINGS**：权限范围较广，普通手势不需要。仅当重启后 Google 仍为默认助理、但语音交互服务被清空时，才考虑启用。请先审阅 [Repair.java](src/Repair.java)。工具在服务启动、延迟复查及长按时检查状态，只在该项为空且默认助理仍匹配 Google 时写回，不覆盖其他非空服务。

仅主用户（用户 0）示例。确认信任所装版本后，按需授权：

~~~sh
adb shell pm grant --user 0 local.plq.navhold android.permission.WRITE_SECURE_SETTINGS
~~~

撤销可选权限：

~~~sh
adb shell pm revoke --user 0 local.plq.navhold android.permission.WRITE_SECURE_SETTINGS
~~~

撤销权限不会撤销之前已经写入的设置。要切换助理，请先关闭快捷手势，再在系统里选择所需助理。

## 兼容性与排查

- 最低 Android 12。实测设备：一加 Ace 6（PLQ110），国行 ColorOS 16 / Android 16，1272 × 2800。其他机型、分辨率和系统版本未全面验证。
- 本工具使用固定像素触摸区，不是系统原生手势。部分安全页面会隐藏悬浮窗，可改用 MiCTS 的快捷磁贴。若影响底部控件，点击通知关闭手势。
- 如果双击无反应，先确认 Gemini 能单独打开。这里打开的是应用对话页，不是系统语音悬浮层。
- 如果已进入「正在启用圈定即搜」但无法圈选，检查 Google Play 更新与模块下载状态。NavHold 不能解除设备、账号或地区限制。
- 关闭「快捷手势」会同时停止前台服务及后续开机恢复。完全移除时，可撤销上述可选权限、恢复系统自启动与耗电选项，再卸载本应用。不会卸载 MiCTS 或 Google。

## 自行构建

Windows，PowerShell 7.3+，JDK 17，Android SDK Platform 37.0 与 Build Tools 37.0.0。设置 JAVA_HOME 和 ANDROID_HOME 后，在仓库根目录运行：

~~~powershell
./build.ps1
~~~

产物为 build/NavHold-unsigned.apk，需使用自己的密钥签名才能安装。脚本不包含发布密钥。不同签名不可直接覆盖已安装的发布版。

## 致谢

圈定即搜入口依赖 [parallelcc/MiCTS](https://github.com/parallelcc/MiCTS)。本项目不打包第三方应用，非 Google、OnePlus 或 OPPO 官方产品。
