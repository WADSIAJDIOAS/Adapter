# 健康伙伴 HealthMate

一款面向日常生活使用的 Android 健康管理应用，主题为「健康」。记录每日步数、饮水、睡眠、体重等数据，提供可视化统计、BMI 计算、健康小贴士、喝水提醒与健康知识问答。

- 项目仓库：https://github.com/WADSIAJDIOAS/Adapter.git
- 项目创建时间：2026-12-19 13:41 (GMT+8)
- 版本：1.0.0（versionCode 1）

## 功能列表

| 模块 | 说明 |
| --- | --- |
| 首页概览 | 今日步数 / 饮水 / 睡眠 / BMI 卡片，进度条，每日健康小贴士 |
| 天气与健康建议 | 从 MSN 中国天气网页获取所选城市实时气温与天气描述，生成个性化健康建议；内置 10 个可选城市，按「城市 + 当天日期」缓存，每天仅联网更新一次，离线自动回退缓存 |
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
- 原生 `HttpURLConnection` + `org.json` 以 HTTPS 访问 MSN 天气网页并解析内嵌 `currentCondition` JSON，`ExecutorService` 子线程请求、`Handler` 回主线程更新 UI
- 「城市 + 自然日」本地缓存策略：`SharedPreferences` 保存上次成功数据与日期，当天不再重复联网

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
│   └── util/                       # 配置、计算、提醒调度、天气仓库（WeatherRepository）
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

## 天气数据来源与更新策略

- 数据来自 [MSN 中国天气网页](https://www.msn.cn/zh-cn/weather/forecast/in-%E5%8C%97%E4%BA%AC%E5%B8%82?weadegreetype=C)，通过 HTTPS 请求带城市经纬度的页面地址，解析网页内嵌的 `currentCondition` JSON 获取实时气温与天气描述；默认城市上海，可在首页卡片点「切换城市」选择北京、上海、广州、深圳、杭州、成都、武汉、西安、南京、重庆共 10 个城市。
- **每天只更新一次**：成功获取后把气温、天气描述、更新时间、城市与当天日期写入应用私有 `SharedPreferences`（`healthmate_weather.xml`）。当天再次打开应用（或切回已更新的同一城市）直接读缓存，不再发起网络请求；仅当用户主动切换到尚未更新的城市，或跨到新的一天时才重新联网。
- 网络不可用时自动回退到上次缓存并显示离线提示，不影响其他功能；用户健康记录始终仅存本机，不上传服务器。

## 应用图标与界面截图

- 应用图标：`assets/app-icon.png`（512×512，由 `ic_launcher_background.xml` 与 `ic_launcher_foreground.xml` 自适应矢量图标渲染生成）
- 界面截图合集：`assets/screenshots/overview.png`
- 单张截图：`assets/screenshots/01_home.png`（首页概览与天气建议）、`02_records.png`（健康记录）、`03_stats.png`（健康统计）、`04_profile.png`（个人中心）、`05_quiz.png`（健康知识问答）、`06_city_picker.png`（天气城市选择）
- 截图均取自 Pixel 7 Pro 模拟器上的实际运行结果。

## 原创性与开源声明

应用全部业务代码、布局、图标矢量路径均为本项目独立编写，未复制任何他人项目代码。使用的开源组件（AndroidX / Material / Gradle 插件等）的完整说明见 [OPEN_SOURCE.md](OPEN_SOURCE.md)。提交记录与项目创建时间见 [COMMIT_LOG.md](COMMIT_LOG.md)。
