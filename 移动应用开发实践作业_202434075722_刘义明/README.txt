移动应用开发技术课程设计作业材料
开发者：刘义明  学号：202434075722

一、文件清单
1. 202434075722_刘义明_实验报告.docx   完整课程设计报告（22 页，含需求分析、总体设计、数据库设计、关键实现、测试、11 张截图、自检表、参考文献）
2. 运行界面截图/                        11 张界面截图（720×1280，按“学号_姓名_截图NN_页面名.png”命名）
3. 工程源码/AttendanceApp/             完整 Android Studio 工程源码（Kotlin + Gradle，共 44 个文件）
4. 202434075722_刘义明_工程源码.zip     工程源码压缩包（与“工程源码”目录内容一致）
5. 图3-1_功能模块图.png                 报告图 3-1 单独文件
6. 图3-2_页面跳转图.png                 报告图 3-2 单独文件
7. README.txt                           本说明

二、工程源码说明
- 包名：com.example.attendance；minSdk 26，targetSdk 34；Kotlin 1.9.24；Gradle 8.7；AGP 8.5.2；JDK 17。
- 数据层：SQLiteOpenHelper（user / schedule / checkin 三张表，开启外键与级联删除）、PasswordHasher（PBKDF2WithHmacSHA256 + 随机盐）、UserDao / ScheduleDao / CheckinDao。
- 界面层：LoginActivity、RegisterActivity、MainActivity（今日课表、签到/签退、广播刷新）、ScheduleEditActivity、RecordActivity（按月记录与统计）、SettingsActivity（提醒开关、退出、版权说明）。
- 后台任务：WorkManager 周期任务（ReminderWorker / ReminderScheduler）与 NotificationHelper。
- 测试：app/src/test 下 JUnit 单元测试；app/src/androidTest 下 Espresso 界面测试。

三、编译运行步骤
1. 用 Android Studio 打开“工程源码/AttendanceApp”目录，等待 Gradle Sync。
2. 如提示缺少 Gradle Wrapper JAR，按 Android Studio 提示重新生成 Wrapper，或使用本机 Gradle 8.7。
3. 连接 Android 8.0 及以上设备或启动 API 34 模拟器，点击 Run。
   命令行：gradlew assembleDebug 生成 app/build/outputs/apk/debug/app-debug.apk，adb install -r 安装。
4. 首次启动进入登录页，先“立即注册”创建账号，再登录体验。

四、说明
- 报告第 7 章已内嵌全部 11 张截图，并逐张说明“本图证明什么”。
- 截图文件与报告中引用的“截图 01～11”一一对应。
- 本机缺少 Android SDK / JDK，未能在本机编译生成 APK，因此压缩包中未附 APK；请在 Android Studio 中打开工程编译生成。
- 封面“专业班级”“指导教师”如与实际不符，请按学校要求自行修改。
