# 红包雷达 (Red Packet Reminder)

一款安全、轻量的 Android 红包提醒工具。基于系统标准 `NotificationListenerService`（通知使用权）在本地监听通知关键词，收到红包消息时立即触发**提示音 + 强震动 + 中文语音播报（TTS）+ 高优先级顶部通知**。

> **安全说明**：本应用仅在本地读取通知关键词并触发提醒，不模拟点击、不注入任何第三方应用、不上传任何消息内容。

## 主要功能

- **多应用支持**：微信、QQ、企业微信、钉钉、支付宝（可按需开关）
- **多维度强提醒**：提示音、三段强震动、中文 TTS 语音播报（“来红包了，来自某某”）、顶部高优先级通知（点击直达原聊天）
- **自定义规则**：支持自定义触发关键词（如 `[微信红包]`、`[QQ红包]`）与忽略关键词/黑名单（如 `优惠券`、`广告` 或特定群名）
- **免打扰时段**：支持跨夜时段（如 23:00 - 07:00）
- **提醒记录与统计**：查看今日/累计提醒次数与最近红包历史，内置“测试提醒”按钮

## 如何用你的签名自动打包发布 Release

仓库已配置 GitHub Actions 自动签名打包工作流（`.github/workflows/release.yml`），按以下步骤配置一次即可自动签名并发布到 GitHub Releases：

### 1. 将签名文件（`.jks` / `.keystore`）转为 Base64

- **macOS / Linux**：
  ```bash
  base64 -i your-release.jks | tr -d '\n'
  ```
- **Windows (PowerShell)**：
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("your-release.jks"))
  ```

### 2. 在 GitHub 仓库中添加 Secrets

打开仓库的 **Settings → Secrets and variables → Actions → New repository secret**，添加以下 4 个 Secret：

| Secret 名称 | 说明 |
| --- | --- |
| `SIGNING_KEY_BASE64` | 第 1 步生成的 Base64 字符串 |
| `KEYSTORE_PASSWORD` | Keystore 密码（`storePassword`） |
| `KEY_ALIAS` | 签名别名（`keyAlias`） |
| `KEY_PASSWORD` | Key 密码（`keyPassword`） |

### 3. 触发签名打包并发布 Release

支持以下任意一种方式：

- **方式 A（推荐）：在 GitHub 网页手动触发**
  1. 进入仓库 **Actions → Signed Release APK**
  2. 点击 **Run workflow**，填写版本号（例如 `v1.0.0`）并运行
  3. 等待构建完成，签名后的 APK 和 `SHA256SUMS.txt` 会自动发布到 **Releases** 页面

- **方式 B：推送 Tag 自动触发**
  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```

## 本地构建

```bash
# 运行单元测试
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug
```

如需本地签名打包，可在项目根目录创建 `keystore.properties`（已被 `.gitignore` 忽略）：

```properties
storeFile=/path/to/your-release.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

然后运行：

```bash
./gradlew assembleRelease
```
