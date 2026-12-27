# 项目提交日志

- 项目：健康伙伴 HealthMate
- 仓库：https://github.com/WADSIAJDIOAS/Adapter.git
- **项目创建时间：2026-12-19 13:41（GMT+8）**
- 分支：master

## 本次项目提交明细（按时间顺序）

| 序号 | 提交 ID | 时间 (GMT+8) | 提交信息 | 说明 |
| --- | --- | --- | --- | --- |
| 1 | `1eb636a` | 2026-12-19 13:51 | chore: 初始化 Android Studio 项目骨架 (HealthMate) | 创建 Gradle 9.6.0 / AGP 9.4.1 工程、Gradle Wrapper、Manifest 骨架、.gitignore，验证最小工程 assembleDebug 成功 |
| 2 | `864d74f` | 2026-12-19 13:58 | feat: 数据层与基础设施 | 实现 HealthDatabase（SQLite）、HealthRecord、HealthPrefs、HealthUtils、提醒调度器与广播接收器；添加主题、颜色、字符串、图标等资源 |
| 3 | `8ac7f98` | 2026-12-19 13:58 | feat: 四大功能页面与界面交互 | 实现 MainActivity 底部导航、首页/记录/统计/我的四个 Fragment、RecordAdapter、自绘 BarChartView 及全部 XML 布局 |
| 4 | `b5cd290` | 2026-12-19 13:59 | feat: 增加健康知识问答模块 | QuizActivity：5 道健康常识题、单选、计分、结果弹窗与重答，从个人中心跳转 |
| 5 | `9f1a58f` | 2026-12-19 13:59 | docs: 添加 README、开源声明与提交日志 | 说明功能、技术栈、构建安装步骤、开源组件与原创性 |
| 6 | `a9a53e0` | 2026-12-19 14:01 | chore: 合并仓库已有提交历史 | 以 ours 策略合并远端原有提交 d6f3fe6，保留历史记录 |
| 7 | `4d3bd35` | 2026-12-19 14:01 | chore: 归档仓库原有 Adapter 项目至 legacy-Adapter/ | 原有其他项目完整保留于 legacy-Adapter/，不参与本应用构建 |
| 8 | `f213e3c` | 2026-12-19 14:01 | fix: 补充自适应启动图标资源 | 添加 mipmap-anydpi-v26 自适应图标，兼容 Android 8.0+ |
| 9 | `0ffadd6` | 2026-12-19 14:05 | docs: 更新构建验证结果 | 记录 APK 签名验证与模拟器安装、启动、交互测试结果 |
| 10 | `fa63397` | 2026-12-20 23:33 | fix: 修正 Manifest 中广播接收器类名路径 | 补充 `.receiver` 包前缀，消除 Android Studio 中两个 Unresolved class 报错，重新 assembleDebug 通过 |
| 11 | `080bce9` | 2026-12-24 20:04 | docs: 添加应用图标与界面截图 | 在 assets/ 中补充 512×512 应用图标、五张界面截图与合集图，并更新 README 说明 |
| 12 | `95c6859` | 2026-12-27 19:05 | feat: 增加天气与健康建议（每日仅联网一次、可选城市） | 新增 WeatherRepository（HttpURLConnection + org.json）、首页天气卡片与城市选择器；按「城市 + 自然日」缓存到 SharedPreferences，当天不重复联网，离线回退缓存；补充 INTERNET 权限与文档 |
| 13 | `252c517` | 2026-12-27 21:10 | feat: 天气数据源改为 MSN 中国天气网页 | 按城市构造带 loc 经纬度参数的 MSN 天气页面地址，解析内嵌 currentCondition JSON 得气温与天气描述；保留每日一次缓存与离线回退；同步更新 README 与 OPEN_SOURCE |

> 仓库原有提交 `d6f3fe6 获取网络数据，参数传入计算`（2026-11-16）为历史内容，与本次健康主题应用无关。

## 构建与运行验证记录

- `assembleDebug` 构建成功，无编译错误。
- APK 已用 Android Debug 证书签名，`apksigner verify` 通过。
- 在 Pixel 7 Pro 模拟器（Android 17 / API 37）上 `adb install -r` 安装成功，应用正常启动。
- 已验证：首页渲染、喝水快速记录（+200ml 并持久化）、记录列表、统计柱状图（饮水 7 天趋势）、个人中心、健康问答页面切换，运行期间无 FATAL 崩溃。

## 查看命令

```bash
git log --format='%h  %ad  %s' --date=format:'%Y-%m-%d %H:%M'
```
