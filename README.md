<p align="center">
  <img src="docs/images/logo.png" width="112" alt="EsjzoneViewer 标志">
</p>

<h1 align="center">EsjzoneViewer</h1>

<p align="center">
  面向 Android 的非官方 ESJ Zone 阅读客户端<br>
  把追更的小说收进书架，下载后离线阅读，随时回到上次读到的段落。
</p>

<p align="center">
  <a href="https://github.com/breakyuna/EsjzoneViewer/releases"><img src="https://img.shields.io/github/v/release/breakyuna/EsjzoneViewer?label=APK" alt="前往 GitHub Releases 下载 APK"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 10 及以上">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="GPL-3.0"></a>
</p>

<p align="center">
  <a href="#download">安装与上手</a> ·
  <a href="#preview">界面预览</a> ·
  <a href="#features">主要功能</a> ·
  <a href="#usage-notes">数据与备份</a> ·
  <a href="#feedback">反馈问题</a> ·
  <a href="#development">参与开发</a>
</p>

<a id="download"></a>

## 安装与上手

**[从 GitHub Releases 下载 APK](https://github.com/breakyuna/EsjzoneViewer/releases)**

首次使用需要 Android 10（API 29）或更高版本、网络连接和一个 ESJ Zone 账号。

1. 展开所选版本的 **Assets**，下载并安装以 `EsjzoneViewer-` 开头、以 `.apk` 结尾的文件。在应用列表中打开 **Esjzone**。
2. 输入 ESJ Zone 账号的邮箱和密码，点「登录」。应用会尝试将邮箱和密码分别提交给 `www.esjzone.cc` 和 `www.esjzone.one`，自动使用最先登录成功的站点。
3. 点「选择文件夹」，在共享存储中新建或选择一个专用文件夹，授权后点「下一步」。应用会把下载的章节和自动备份保存在这里。
4. 在「主页」搜索作品，打开详情页，点章节名开始阅读。点「收藏」可把作品加入「书架」，下次也可以从「历史」继续读。

从「个人资料」进入「设置」，可以更改存储位置、切换站点，或在「关于」中点「检查更新」。

<a id="preview"></a>

## 界面预览

<p align="center">
  <img src="docs/images/preview.jpg" width="1200" alt="主页、历史、书架和个人资料">
</p>

<details>
<summary>展开查看阅读统计、本地书签、设置和下载</summary>

<p align="center">
  <img src="docs/images/preview-features.jpg" width="1200" alt="阅读统计、本地书签、应用设置和下载">
</p>

</details>

<a id="features"></a>

## 主要功能

### 找书与追更

- 在主页浏览热门推荐和最新更新，按分类、关键词或作者找书。可以隐藏热门推荐，也可以在搜索时排除标签。
- 用分组整理书架，批量移动作品，在列表和网格视图之间切换。按书名、作者或已缓存的标签搜索书架时，简繁体都能匹配。
- 浏览论坛、留言板和灌水楼，参与作品与章节讨论。在「个人资料」中查看系统消息、我的回复和经验记录。

### 阅读与标注

- **上下滚动**时，向右滑出目录，向左查看 ESJ 章节评论。**左右分页**时，可选平移、淡入淡出或覆盖动画，也可开启下拉添加书签。两种模式都支持点击两侧或按音量键翻页。
- 调整字号、行距、页边距和首行缩进，或下载思源宋体、思源黑体和霞鹜文楷。也可以用自己的照片作背景，调整亮度和工具栏。
- 支持简繁转换。遇到同一角色有多种译名时，可为单本书或所有作品设置人名替换规则。
- 在目录中搜索章节，或用**段落书签**回到喜欢的片段。同一章可以添加多个书签。开启「长按划线」后，还可以拖动选中同一屏内的多段文字。
- 在「个人资料 → 阅读统计」查看阅读时长、趋势、书籍排行和标签分布。[「无痕模式」只暂停统计](#history)。

应用支持中英文界面和深浅主题，Android 12 及以上还可使用动态取色。你可以自定义导航顺序和启动页，也可以选择启动时自动打开上次阅读的章节。平板横屏空间充足时，书架会显示多列，作品详情和目录也能并排查看。

### 离线阅读与导出

在作品详情页点「下载到本地」，可以下载全书或选择部分章节。遇到需要密码的章节，可在详情页输入密码后继续下载。想边读边保存，可在「设置 → 下载设置」开启「自动保存已加载章节」。

| 想做什么 | 操作 |
| --- | --- |
| 断网后继续读 | 打开「个人资料 → 下载」，选择作品和已保存的章节，无需导出。 |
| 补齐章节或插图 | 在「下载」中打开作品，按提示选择「继续下载」「检查新章节」或「补全图片」。 |
| 用其他阅读器打开 | 在作品详情页打开下载面板，在「导出本地副本」下选择 TXT 或 EPUB，再勾选已下载的章节。 |

不必等到整本书下载完，暂停下载后就能导出已保存的章节。EPUB 会打包可用的本地封面和插图。没有封面图片时，应用会用书名和作者生成封面页。

> **未保存的章节和图片需要联网获取。** 如果看到「暂时无法访问小说」，可能是站点异常或作品已下架。可以稍后重试，或从「下载」打开本机已有的章节。

<a id="usage-notes"></a>

## 数据与备份

<a id="history"></a>

### 本地历史和网站观看记录有什么区别？

「历史」分为「本地历史」和「云端历史」。本地历史用于恢复阅读位置，**不会上传到网站**。两边的记录可以分别删除，互不影响。

网站会把登录后最后访问的章节记为该书的观看位置。即使正文来自下载或缓存，应用也会在需要更新当前账号的观看位置时，尝试联网请求该章节页。应用没有关闭这项更新的开关。

**「无痕模式」只暂停阅读统计。** 开启后，本地历史和网站观看记录仍可能更新。

后台下载或批量解锁结束后，应用会尝试把网站记录恢复到任务开始前的位置。如果期间继续阅读，则优先保留新进度。如果确认此前没有记录，也没有新的阅读进度，应用会尝试让记录停在第一章。

### 从书架移除作品会删掉下载吗？

不会。书架以本地数据为准，网站收藏会补入书架。移除作品时，应用会尝试取消网站收藏，已下载章节、书签和阅读历史仍会保留。单独删除下载也不会移除书架上的作品。

### 换机或重装前要保存什么？

在「设置 → 备份设置」选择要保留的书架及分组、书签、划线、阅读设置、本地历史、阅读统计和搜索历史。点「导出备份」，保存好 ZIP 文件。

**手动和自动备份默认都不含下载内容。** 想保留离线章节，可以任选一种方式。

- 想把章节**打包进 ZIP**，请在手动导出和导入时都勾选「下载」。
- 想**单独保留下载文件**，请保存整个公用文件夹。重新授权该文件夹后，在「下载」页点「重新扫描下载」。扫描能找回章节，书签、划线和阅读历史仍需从 ZIP 恢复。

换机时，把 ZIP 和单独保留的文件夹复制到新设备。登录后，在「备份设置」勾选需要恢复的类别，再点「导入备份」。**书架只补入缺少的书目，备份中其他已勾选的类别会覆盖本机对应数据。**

自动备份默认关闭，可在「设置」中开启。备份不含登录凭据、章节密码、网站收藏、云端历史、阅读设置以外的应用设置或临时缓存。详见[本地备份与书架分组](LOCAL_BACKUP.md)。

### 内容来源与网络访问

- 小说、封面、章节和评论主要来自 ESJ Zone。应用在本机分别保存两个站点的登录会话，切换站点后可能需要用同一账号补登。
- 部分作品目录链接到轻小说文库（文库 8）。阅读或下载这些章节会访问该站点，遇到站点验证时可在应用内完成。
- 检查更新、下载 APK 和阅读字体时会访问 GitHub 及其文件服务，这些请求不携带 ESJ Zone 登录会话。
- 可在「设置」关闭「显示成人内容」。关闭后只隐藏明确标为成人内容的作品，分类未知的作品仍会显示。

<a id="feedback"></a>

## 反馈问题

可以通过模板[提交错误报告](https://github.com/breakyuna/EsjzoneViewer/issues/new?template=bug_report.yml)，也欢迎[提出功能建议](https://github.com/breakyuna/EsjzoneViewer/issues/new?template=feature_request.yml)。报告问题时，请附上应用版本、Android 版本、设备型号、当前站点、复现步骤、预期结果和实际表现。

如需附上日志，可在「设置 → 系统日志」中导出。**请先移除截图和日志中的个人信息、密码、Cookie 和其他凭据。** 涉及账号或凭据的安全问题请按[安全说明](SECURITY.md)私下报告，勿在公开 Issue 中披露。

<a id="development"></a>

## 参与开发

准备好 JDK 17 和 Android SDK Platform 37，用 Android Studio 打开仓库根目录。等 Gradle 同步完成，选择 `app` 模块，在设备或模拟器上运行。也可以在项目根目录使用自带的 Gradle Wrapper。

```powershell
# Windows PowerShell 下构建调试版 APK
.\gradlew.bat :app:assembleDebug

# 构建本地性能测试版 APK
.\gradlew.bat :app:assemblePerformance

# 运行 JVM 单元测试和 Android Lint
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug --build-cache
```

macOS 和 Linux 下将 `.\gradlew.bat` 换成 `./gradlew`。调试版 APK 位于 `app/build/outputs/apk/debug/`。

测试滑动和转场流畅度时，在 Android Studio 的 Build Variants 中将 `app` 切换到 `performance`，再点击 Run。该版本沿用 Release 优化和本地 Debug 签名，与调试版共用包名和数据，安装时会覆盖同签名的调试版。需要断点调试时切回 `debug`。

应用使用 Kotlin、Jetpack Compose、Material 3 和 Navigation 3 构建界面，使用 Room 和 DataStore 保存本地数据，通过 OkHttp 和 Jsoup 请求并解析网页。WorkManager 负责后台下载和定时备份。

- [协作指南](AGENTS.md) · [Pull Request 模板](.github/pull_request_template.md)
- [阅读器手势](docs/reader-gestures.md) · [宽屏布局](docs/wide-layout.md) · [启动与存储维护说明](docs/maintenance-notes.md)
- [站点接口与页面解析笔记](NETWORK/) · [应用更新流程](NETWORK/APP_UPDATES.md) · [启动 Baseline Profile 生成说明](baselineprofile/README.md)

<a id="origin-and-rights"></a>
<a id="acknowledgements"></a>

## 项目来源、致谢与许可

EsjzoneViewer 基于 [DeeChael](https://github.com/DeeChael) 的 [Esjzone](https://github.com/DeeChael/Esjzone) 继续开发，由 [breakyuna](https://github.com/breakyuna) 维护。感谢原作者和所有参与开发、测试与反馈的贡献者。

本项目独立于 ESJ Zone 官方，站点分析笔记仅供开发参考。小说、插画和封面等内容归各自权利人所有。阅读、下载和导出时请遵守原站规则，尊重作者与译者权益。站点运营方或权利人可通过 [GitHub Issues](https://github.com/breakyuna/EsjzoneViewer/issues) 联系维护者。

项目采用 [GNU General Public License v3.0](LICENSE)，保留原始版权与许可信息。感谢 Jetpack Compose、Material 3、Room、AndroidX Navigation 3、[OkHttp](https://github.com/square/okhttp)、[Coil](https://github.com/coil-kt/coil)、[Gson](https://github.com/google/gson)、[Jsoup](https://github.com/jhy/jsoup)、[RE2/J](https://github.com/google/re2j)、[Telephoto](https://github.com/saket/telephoto) 等开源项目，以及思源宋体、思源黑体和霞鹜文楷的字体作者。

[第三方依赖](app/src/main/assets/open_source_licenses/)和[阅读字体](app/src/main/assets/font_licenses/)各自遵循其许可协议。可在「设置 → 关于 → 开源许可」离线查看来源和完整许可文本。新增依赖时请同步补充归属和许可。
