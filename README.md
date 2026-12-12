# 古文学习

一个类似「古文岛」的离线古诗文阅读 Android App。所有诗文内置在应用中，**无需联网、无需账号、无广告**。

基于 Kotlin + Jetpack Compose + Material 3，由 GitHub Actions 自动构建 APK，本地不需要安装任何开发工具。

## 功能

- **每日一篇**：每天推荐一首诗文
- **分类浏览**：诗经、楚辞、宋词、古文观止
- **全文搜索**：按标题、作者或原文检索
- **沉浸阅读**：可调字号、深色主题、段落卡片式排版
- **收藏夹**：喜欢的诗文本地保存
- **完全离线**：数据内置，不请求任何网络接口

## 内容

约 980 篇诗文，来自开源项目 [chinese-poetry](https://github.com/chinese-poetry/chinese-poetry) 及公版古文：

| 分类 | 篇数 |
|---|---|
| 诗经 | 305 |
| 楚辞 | 65 |
| 宋词 | 600 |
| 古文 | 10 |

数据文件：`app/src/main/assets/data/catalog.json`。重新生成数据的脚本是 `build_data.py`（在仓库根目录的说明中）。

## 下载安装

1. 打开本仓库的 **Actions** 标签
2. 选择最近一次成功的 **Build Android APK** 工作流
3. 在页面底部 **Artifacts** 下载 `GuwenStudy-debug`
4. 解压得到 `GuwenStudy-debug.apk`，传到手机安装（首次需允许“安装未知来源应用”）

也可以在 Releases 页面下载（如有发布）。

## 本地开发（可选）

需要 JDK 17 + Android SDK（API 35）：

```bash
./gradlew assembleDebug
```

运行单元测试：

```bash
./gradlew testDebugUnitTest
```

## 技术说明

- 命名空间：`com.guwenstudy.app`
- `compileSdk` / `targetSdk` = 35，`minSdk` = 26（Android 8.0+）
- 依赖：Compose、Material 3、kotlinx.serialization、DataStore（SharedPreferences）
- 构建工作流：`.github/workflows/android.yml`，push 到 `main` 自动触发

## 数据来源与许可

诗文内容为公有领域古籍，数据整理自 chinese-poetry 开源项目。本项目代码可用于学习和个人使用。
