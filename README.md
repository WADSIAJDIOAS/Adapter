# 健康伙伴 HealthMate

一款面向日常生活使用的 Android 健康管理应用，主题为「健康」。记录每日步数、饮水、睡眠、体重等数据，提供可视化统计、BMI 计算、健康小贴士、喝水提醒与健康知识问答。

- 项目仓库：https://github.com/WADSIAJDIOAS/Adapter.git
- 项目创建时间：2026-12-19 13:41 (GMT+8)
- 版本：1.0.0（versionCode 1）

## 功能列表

| 模块 | 说明 |
| --- | --- |
| 首页概览 | 今日步数 / 饮水 / 睡眠 / BMI 卡片，进度条，每日健康小贴士 |
| 快速记录 | 一键记录步数、一杯水（200ml）、睡眠时长、体重 |
| 健康记录 | 新增、查看、删除记录，使用 SQLite 本地持久化 |
| 健康统计 | 近 7 天步数 / 饮水 / 睡眠 / 体重柱状图，自绘 View，含累计、日均、记录天数 |
| 个人中心 | 昵称、身高、体重、年龄、性别设置，BMI 自动更新 |
| 每日目标 | 自定义步数、饮水、睡眠目标 |
| 喝水提醒 | 通过 AlarmManager + BroadcastReceiver + NotificationChannel 定时提醒，重启后自动恢复 |
| 健康问答 | 5 道健康常识题，答题计分 |

## 技术栈与知识点

- Android Studio + Gradle 9.6.0 + Android Gradle Plugin 9.4.1
- Java 17、XML 布局、ViewBinding、Material Components
- `AppCompatActivity` + `Fragment` + `BottomNavigationView` + `TabLayout`
- `RecyclerView` + `Adapter` + `CardView`
- `SQLiteOpenHelper` 原生数据库，`SharedPreferences` 配置存储
- `AlarmManager`、`BroadcastReceiver`、`NotificationChannel`（含 Android 13 通知权限申请）
- 自定义 `View` + `Canvas` 绘制柱状图
- `AlertDialog` / `MaterialAlertDialogBuilder` 交互

## 目录结构

```
HealthMate/
├── app/src/main/java/com/wadsiajdioas/healthmate/
│   ├── MainActivity.java           # 主容器与底部导航
│   ├── QuizActivity.java           # 健康知识问答
│   ├── data/HealthDatabase.java    # SQLite 数据库
│   ├── model/HealthRecord.java     # 数据模型
│   ├── receiver/                   # 喝水提醒广播与开机恢复
│   ├── ui/                         # 四个 Fragment、适配器、自绘图表
│   └── util/                       # 配置、计算、提醒调度工具
├── app/src/main/res/               # 布局、drawable、菜单、字符串
├── app/build.gradle
└── README.md / OPEN_SOURCE.md / COMMIT_LOG.md
```

> 说明：本仓库原本存在一个与本项目无关的旧项目（Adapter 网络数据示例），已完整保留在 `legacy-Adapter/` 目录，不参与本应用的构建。本次提交的独立应用位于仓库根目录。

## 构建与安装

1. 使用 Android Studio 打开项目根目录（首次打开会自动下载 Gradle 9.6.0）。
2. 若无 Android Studio，可在项目根目录执行：

```bash
./gradlew assembleDebug
```

3. 生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`，可通过 `adb install` 安装到 Android 7.0（API 24）及以上设备。

本项目 `compileSdk 37` / `minSdk 24` / `targetSdk 37`。已在 Pixel 7 Pro 模拟器（Android 17 / API 37）完成安装与启动验证。

## 应用图标与界面截图

- 应用图标：`assets/app-icon.png`（512×512，由 `ic_launcher_background.xml` 与 `ic_launcher_foreground.xml` 自适应矢量图标渲染生成）
- 界面截图合集：`assets/screenshots/overview.png`
- 单张截图：`assets/screenshots/01_home.png`（首页概览）、`02_records.png`（健康记录）、`03_stats.png`（健康统计）、`04_profile.png`（个人中心）、`05_quiz.png`（健康知识问答）
- 截图均取自 Pixel 7 Pro 模拟器上的实际运行结果。

## 原创性与开源声明

应用全部业务代码、布局、图标矢量路径均为本项目独立编写，未复制任何他人项目代码。使用的开源组件（AndroidX / Material / Gradle 插件等）的完整说明见 [OPEN_SOURCE.md](OPEN_SOURCE.md)。提交记录与项目创建时间见 [COMMIT_LOG.md](COMMIT_LOG.md)。
