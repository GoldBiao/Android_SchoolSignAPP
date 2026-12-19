# 校园人脸识别签到系统（Android 16/17 + Spring Boot + Docker）

包含教师端 Android App（`school_sign_app`）、后端与管理后台（`school_sign_server`）及数据库初始化脚本（`mysql/db_school_sign.sql`）。

## 一、后端 + MySQL 一键启动（Docker Compose）

确保本机已安装 Docker Desktop / Docker Engine：

```bash
# 1. 可选：复制环境变量模板并填入你的百度智能云人脸 API Key
cp .env.example .env

# 2. 一键拉起 MySQL 8.0（自动建库并导入 SQL）与 Spring Boot 后端
docker compose up -d --build
```

启动完成后：
- **管理后台网页**：打开浏览器访问 `http://localhost:8080/login.html`
- **默认教师测试账号**：见 `mysql/db_school_sign.sql`（或直接在登录页注册新教师账号）
- **停止服务**：`docker compose down`（加 `-v` 会同时清空数据库卷）

## 二、Android 客户端安装与联调

1. **直接下载 APK**：进入本仓库 GitHub **Actions** 页面，点击最新一次成功的 `CI - Server Tests & Android Debug APK` 构建，在底部 **Artifacts** 下载 `school-sign-debug-apk` 解压安装即可（适配 Android 8.0 ～ Android 16/17）。
2. **本地开发**：用最新版 Android Studio（JDK 17）打开 `school_sign_app` 目录即可 Sync 并运行。
3. **配置后端地址**：打开 App，在登录页点击 **“服务器地址设置”**，填入：
   - 手机真机（同局域网）：`http://<电脑局域网IP>:8080/sign`
   - Android 模拟器：`http://10.0.2.2:8080/sign`
