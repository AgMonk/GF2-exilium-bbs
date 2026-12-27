# GitHub Actions 自动发布计划

## 目标

把 GitHub 作为主要发布源：推送版本 tag 后自动测试、构建正式 APK，并创建/更新 GitHub Release，客户端「设置 → 更新」直接读取 GitHub Releases 提供下载。

## 触发规则

| 方式 | 触发条件 | 产物/行为 |
|---|---|---|
| 正式版 tag | 推送 `v<版本号>`（如 `v0.2.4`） | 跑单测 + `assembleRelease`，创建正式 GitHub Release，上传 APK |
| 开发版 tag | 推送 `android-dev-yyyyMMdd-HHmmss` | 跑单测 + `assembleRelease`，创建预发布（prerelease）GitHub Release，上传 APK |
| 手动触发 | Actions 页面 `workflow_dispatch`，填写已有 tag | 用该 tag 重新构建并覆盖上传对应 Release 附件 |

其他 tag（如 `v0.1.9-apple`）不满足发布规则时，工作流只记录 notice 并跳过构建。

## Secrets（必须在 GitHub 仓库 Settings → Secrets and variables → Actions 配置）

| Secret | 内容 | 本地生成方式（PowerShell） |
|---|---|---|
| `RELEASE_JKS_BASE64` | 正式签名 `jks/release.jks` 的 Base64（单行） | `[Convert]::ToBase64String([IO.File]::ReadAllBytes("jks\release.jks"))` |
| `DEBUG_JKS_BASE64` | 调试签名 `jks/debug.jks` 的 Base64（单行） | `[Convert]::ToBase64String([IO.File]::ReadAllBytes("jks\debug.jks"))` |
| `PROPS_PROPERTIES_BASE64` | `jks/props.properties` 的 Base64（单行，保留原 KEYS 与路径） | `[Convert]::ToBase64String([IO.File]::ReadAllBytes("jks\props.properties"))` |

说明：`jks/` 在 `.gitignore` 中，不进入仓库；工作流先从 Secrets 解码还原到 `jks/`，再执行 Gradle。`app/build.gradle` 已兼容 `/jks/...` 与仓库根目录两种路径解析。

## API 依赖处理（`kot.gin.retrofit:api-gf2bbs-exilium:0.0.8`）

GitHub Runner 上不存在本机 `D:\work\repo\cvpt_maven_repository` 的本地 Maven 产物，所以工作流在同一 job、构建 App 之前：

1. 从 `https://github.com/AgMonk/retrofit-api.git` 克隆 API 仓库（公开仓库，无需额外凭据；Gitee 同名仓库匿名 clone 会被要求登录，因此 GitHub Actions 使用 GitHub 上的镜像仓库）；
2. 执行 `./gradlew :common-jackson:publishToMavenLocal :common-retrofit:publishToMavenLocal :api-gitee-rest:publishToMavenLocal :api-gf2bbs-exilium:publishToMavenLocal --no-daemon`，把 App 依赖的 `api-gf2bbs-exilium:0.0.8`、`api-gitee-rest:0.0.1` 及其传递依赖 `common-retrofit`、`common-jackson` 发布到 Runner 的 `~/.m2/repository`；
3. App 的 `settings.gradle` 第一顺位仓库是 `mavenLocal()`，随后正常解析依赖。

补充：CI 环境下 `settings.gradle` 只使用 `google()`、`mavenCentral()`、`gradlePluginPortal()`、`JitPack` 官方仓库，不使用阿里云镜像（海外 Runner 访问阿里云偶发 502）；签名配置读取 `jks/props.properties` 使用仓库根目录相对路径，兼容 Windows 本地与 Linux Runner。

本地开发仍通过 `mavenLocal()` 读取 `D:\work\repo\cvpt_maven_repository` 中已发布的 `0.0.8`；推送 API 仓库改动时需同时同步到 Gitee `origin` 和 GitHub `github` 两个远端。

后续可选优化：把 API 包发布到 GitHub Packages 或 Maven Central，改为 `githubPackages` 仓库 + `GITHUB_TOKEN` 拉取，去掉对 Gitee 仓库的构建时依赖。

## Android 构建环境

- Runner：`ubuntu-latest`
- JDK：Temurin 17（`actions/setup-java@v4`，开启 Gradle 缓存）
- Android SDK：Runner 自带 `ANDROID_HOME` 与 cmdline-tools；工作流显式安装 `platforms;android-36.1`、`build-tools;36.1.0`、`platform-tools`，先接受 licenses
- Gradle：项目自带 Gradle 9.3.1 wrapper，首次构建会从腾讯云镜像下载
- 构建命令：`./gradlew :app:testDebugUnitTest --no-daemon`、`./gradlew :app:assembleRelease --no-daemon`

## 发布与回滚

- Release 由 `gh release create/upload` 使用内置 `GITHUB_TOKEN` 创建，需要工作流权限 `contents: write`。
- 同一 tag 重跑时用 `gh release upload --clobber` 覆盖 APK，不删除 Release。
- 回滚：删除错误 Release 后重新推送/手动触发正确 tag 的构建；客户端只展示最近 5 个正式版，不依赖单一 `latest`。

## 客户端读取约定

- 正式版：`GET https://api.github.com/repos/AgMonk/GF2-exilium-bbs/releases?per_page=30`，过滤 `draft=false`、`prerelease=false`、tag 匹配 `^v\d+(\.\d+)*$`，最多 5 个。
- 开发版：同一接口过滤 `draft=false`、`prerelease=true`、tag 匹配 `^android-dev-\d{8}-\d{6}$`，最多 5 个。
- 请求与下载：`https://v4.gh-proxy.org/` 代理优先，直连兜底。
- 缓存：MMKV 缓存筛选结果 6 小时；手动刷新强制回源；冷启动最多每 24 小时静默检查一次正式版，可在「设置 → 更新」关闭。

## 首次配置步骤

1. 在 GitHub 仓库配置上面 3 个 Secrets。
2. 准备正式版本提交并打 tag：`git tag v0.2.4 && git push github v0.2.4`。
3. 观察 Actions `Android Release` 执行；完成后在 GitHub Releases 看到带 APK 的 `v0.2.4`。
4. 在 Android Studio 模拟器验证：设置 → 更新展示发布列表、代理/原地址调用系统 DownloadManager、冷启动更新提示。
5. 可选：同步推送 Gitee：`git push origin master && git push origin v0.2.4`。