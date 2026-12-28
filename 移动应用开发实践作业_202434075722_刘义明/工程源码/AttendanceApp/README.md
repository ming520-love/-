# 班级考勤打卡助手（AttendanceApp）

《移动应用开发技术》课程设计工程源码。

- 开发者：刘义明
- 学号：202434075722
- 包名：`com.example.attendance`
- 开发环境：Android Studio 2024.1、JDK 17、Gradle 8.7、Android Gradle Plugin 8.5.2、Kotlin 1.9.24
- SDK：compileSdk 34，targetSdk 34，minSdk 26（Android 8.0）

## 编译与运行

1. 用 Android Studio 打开本目录（`AttendanceApp`），等待 Gradle Sync 完成。
   - 若本机未安装 Gradle Wrapper JAR，可在 Android Studio 中按提示重新生成 Wrapper，或直接使用本机 Gradle 8.7。
2. 连接 Android 8.0 及以上设备或启动 API 34 模拟器。
3. 点击 Run，或命令行执行：
   - `gradlew assembleDebug` 生成 `app/build/outputs/apk/debug/app-debug.apk`
   - `adb install -r app/build/outputs/apk/debug/app-debug.apk`
4. 首次启动进入登录页，点击“立即注册”创建账号后登录。

## 模块说明

- `data/`：SQLite 数据库（AppDbHelper）、加盐密码哈希（PasswordHasher）、UserDao / ScheduleDao / CheckinDao、数据模型与校验器。
- `ui/`：LoginActivity、RegisterActivity、MainActivity（今日课表、签到签退、广播刷新）、ScheduleEditActivity、RecordActivity（考勤记录与按月统计）、SettingsActivity（提醒、退出、版权说明）。
- `work/`：ReminderScheduler / ReminderWorker（WorkManager 周期提醒）、NotificationHelper（通知渠道与通知）。
- `res/layout/`：各页面与列表项布局。

## 测试

- 单元测试：`gradlew testDebugUnitTest`
- 界面测试：`gradlew connectedDebugAndroidTest`

## 说明

- 登录会话使用 EncryptedSharedPreferences（Android Keystore，AES256_GCM / AES256_SIV）。
- 密码使用 PBKDF2WithHmacSHA256（120000 次迭代）+ 16 字节随机盐保存，不存储明文。
- 删除课程通过 SQLite 外键 ON DELETE CASCADE 级联删除考勤记录。
