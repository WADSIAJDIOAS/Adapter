# 开源组件与源码引用说明

本项目所有业务逻辑代码、UI 布局、矢量图标与文档均为独立编写，未复制或改写任何他人作品。以下列出构建与运行所依赖的开源组件，均为通过 Gradle 依赖声明引入的官方二进制库，**未将任何第三方源码文件复制进本项目源码目录**。

| 组件 | 版本 | 许可证 | 用途 | 官方地址 |
| --- | --- | --- | --- | --- |
| Android Gradle Plugin | 9.4.1 | Apache-2.0 | Android 项目构建 | https://developer.android.com/build |
| Gradle | 9.6.0 | Apache-2.0 | 构建工具 | https://gradle.org |
| Android SDK (API 37) | — | Android SDK License | 编译与运行 | https://developer.android.com/sdk |
| androidx.appcompat:appcompat | 1.6.1 | Apache-2.0 | 兼容性 Activity/主题 | https://developer.android.com/jetpack/androidx/releases/appcompat |
| com.google.android.material:material | 1.10.0 | Apache-2.0 | Material 组件（底部导航、TabLayout、对话框、FAB、Switch） | https://github.com/material-components/material-components-android |
| androidx.constraintlayout:constraintlayout | 2.1.4 | Apache-2.0 | 布局容器 | https://developer.android.com/jetpack/androidx/releases/constraintlayout |
| androidx.recyclerview:recyclerview | 1.1.0 | Apache-2.0 | 记录列表 | https://developer.android.com/jetpack/androidx/releases/recyclerview |
| androidx.cardview:cardview | 1.0.0 | Apache-2.0 | 卡片视图 | https://developer.android.com/jetpack/androidx/releases/cardview |
| androidx.core:core | 1.10.1 | Apache-2.0 | 通知兼容、权限申请 | https://developer.android.com/jetpack/androidx/releases/core |
| androidx.lifecycle:lifecycle-runtime | 2.6.1 | Apache-2.0 | Fragment 生命周期 | https://developer.android.com/jetpack/androidx/releases/lifecycle |

## 外部数据与网络说明

- 天气卡片的数据来自公开网页 **MSN 中国天气**（https://www.msn.cn/zh-cn/weather/forecast），通过 HTTPS GET 请求带城市经纬度 `loc` 参数的页面地址，从网页内嵌的 `currentCondition` JSON 中读取 `currentTemperature`（实时气温）与 `shortCap`（天气描述），无需 API Key，未上传任何用户数据。
- 网络请求与解析使用 Android/JDK 原生 `java.net.HttpURLConnection`、`org.json` 及标准字符串处理，**未引入 OkHttp、Retrofit、Jsoup、Gson 等第三方网络、HTML 解析或 JSON 库**。
- 上述网页仅用于读取公开的天气信息，未复制或引用其页面源码、脚本、样式与图片资源，不属于复制第三方源码。

## 源码引用情况

- **完整说明**：本项目未引用任何第三方项目的源码文件。所有 `app/src/main/java` 与 `app/src/main/res` 下的文件均由本项目独立创建。
- 柱状图 `BarChartView` 为基于 Android 官方 `View` / `Canvas` API 自主实现的绘制逻辑，未使用 MPAndroidChart 等第三方图表库。
- 应用图标 `ic_launcher_foreground.xml` 中的心形与脉搏路径为本项目原创矢量绘制。
- 依赖库的许可证文本可在各库官方仓库查看；本项目按 Apache License 2.0 使用上述组件，并保留其版权声明。

## 许可证

Apache License 2.0 — 详见 https://www.apache.org/licenses/LICENSE-2.0
