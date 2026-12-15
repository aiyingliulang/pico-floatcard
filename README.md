# 浮卡空间 FloatCard Space

Penguin Works · 0.1.0 · 面向 PICO OS 6 的本地专注工作台。

## 构建

用 JDK 17，安装 Android SDK Platform 35、Build Tools 34.0.0、Platform Tools。将 ANDROID_HOME 指向 SDK，或在项目根目录 local.properties 写入 sdk.dir 的绝对路径。首次构建需要 Google Maven、Maven Central、Gradle 分发源和字节跳动 Volcengine 的网络访问。已附 Gradle 8.9 Wrapper，AGP 8.7.3，Kotlin 2.0.21。无需账号、应用密钥或服务器。

```sh
./gradlew :app:assembleSpatialDebug
./gradlew :app:assembleFlatDebug
./gradlew :app:testFlatDebugUnitTest
```

|用途|安装命令|
|---|---|
|PICO OS 6，arm64，Spatial SDK 6.3.4|adb install -r app/build/outputs/apk/spatial/debug/app-spatial-debug.apk|
|普通 Android 8.0+ 或 AVD|adb install -r app/build/outputs/apk/flat/debug/app-flat-debug.apk|

从应用列表启动「浮卡空间」。多设备时在 adb 后加 -s 和设备序列号。两个包名分别为 works.penguin.floatcard 和 works.penguin.floatcard.flat，数据相互隔离。调试签名仅供验证。云构建应明确选 spatial 变体，核对产物包名，勿将 flat 交作空间包。仓库不含发行密钥。

## 使用和验收

1. 在计时卡点「打开任务窗」「打开笔记窗」。任务在左、计时居中、笔记在右。可按系统窗口操作调整位置。标准版在宽度至少 1020 dp 且高度至少 540 dp 时横排，否则纵向滚动。
2. 输入任务并添加。在笔记写多行，点「末行转任务」，保留笔记原文并把最后一条非空行加入清单。已有同名时按钮禁用。勾选第一项，计时卡应显示下一项。移除会直接删除。
3. 选 5、15 或 25 分钟，开始、暂停、继续或重置。暂停后改时长会重置。到点显示「本轮完成」，可再来一轮。仅有界面提醒，无后台闹铃。
4. 用系统操作关闭再打开，检查笔记、任务和进度。运行时按系统时钟截止时间恢复，手动改变设备时间会影响剩余时间。卸载或清除应用数据会删除记录。切勿记录敏感资料，应用私有存储未另外加密。
5. 提交前在 PICO 环境复测窗口位置、输入法、重复打开与关闭、冷启动恢复、倒计时结束和 30 分钟连续使用。Android 的 Robolectric 测试不覆盖 PICO 窗口服务。

## 维护

共享 UI 和状态在 app/src/main 下的 Cards.kt、Board.kt。SharedPreferences 保存 JSON 任务、笔记和计时状态，关闭系统备份。修改数据结构时保留旧键兼容。app/src/spatial 用 Application.launch 注册主窗和两个平面 WindowContainer，均为 480×620 dp，基于 focus 左右间隔 32 dp 请求初始定位，找不到主窗时交给系统。各窗共享应用进程中的 Board。app/src/flat 是单 Activity 布局。

空间接入参考 [PICO Welcome Space](https://github.com/Pico-Developer/PICO-Spatial-SDK-Sample-WelcomeSpace)。升级 SDK 时复核 BOM、系统版本及 app/build.gradle 中仅针对 spatial 的 Compose 模块排除项，防止重复类。首次版本含计时、任务、笔记和跨窗联动。

## 自动化检查

执行 `./gradlew testFlatDebugUnitTest`，首次会另取 Robolectric Android 运行库。DeskTest 在 API 34 的 JVM 模拟环境下驱动真实 Compose 界面，输入两项任务、勾选、切换计时并从本地重新读取数据。暂停时将视图绘制到 `app/build/reports/desk-robolectric.png`，供检查布局。图中是测试数据。此图仅代表 flat 测试界面，无法证明 PICO 系统窗口位置或设备运行情况。
