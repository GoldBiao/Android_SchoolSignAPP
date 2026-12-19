# 校园人脸识别签到系统（Android_SchoolSignAPP）

[![CI - Server Tests & Android Debug APK](https://github.com/GoldBiao/Android_SchoolSignAPP/actions/workflows/ci.yml/badge.svg)](https://github.com/GoldBiao/Android_SchoolSignAPP/actions/workflows/ci.yml)
![Android](https://img.shields.io/badge/Android-8.0%20~%2017%20(API%2026--37)-3DDC84?logo=android&logoColor=white)
![CameraX](https://img.shields.io/badge/CameraX-1.6.2-4285F4)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.1.4%20%7C%20JDK%2017-6DB33F?logo=springboot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker%20Compose-MySQL%208.0%20%2B%20Server-2496ED?logo=docker&logoColor=white)

一套面向课堂考勤场景的 **B/S + C/S 混合架构** 校园人脸识别签到系统，包含 **教师端 Android App**、**Spring Boot 后端 API** 以及 **Layui 网页管理后台**。

> 本项目已从早期的 Android 9 遗留代码完成全面现代化改造：升级至 **Android 16/17 (API 36/37)**、全量迁移 **ViewBinding + CameraX 1.6.2 + Material 3**、清理服务端与客户端僵尸依赖、补齐 **H2 集成测试**、支持 **Docker Compose 一键部署**，并接入 **GitHub Actions 自动测试与 APK 云端构建**。

---

## 系统架构

```mermaid
flowchart LR
    subgraph Client["客户端与管理端"]
        App["教师端 Android App<br/>ViewBinding · CameraX 1.6.2 · Material 3 · OkHttp 4"]
        Web["网页管理后台<br/>Layui · 静态页面"]
    end

    subgraph Server["Spring Boot 后端 (school_sign_server)"]
        API["REST API & 静态资源服务<br/>AppController · FileController"]
        MyBatis["MyBatis 持久层"]
    end

    subgraph Infra["数据与外部服务"]
        DB[("MySQL 8.0<br/>db_school_sign")]
        Baidu["百度智能云人脸识别 API<br/>1:N 人脸搜索"]
        Uploads[("上传文件存储<br/>/app/uploads")]
    end

    App -- "HTTP Form / Base64 人脸图" --> API
    Web -- "AJAX / 页面访问" --> API
    API --> MyBatis --> DB
    API -- "人脸注册 / 检索" --> Baidu
    API --> Uploads
```

---

## 技术栈一览

| 模块 | 核心技术 | 说明 |
| :--- | :--- | :--- |
| **Android 客户端** (`school_sign_app`) | Gradle 9.4.1 · AGP 9.2.1 · Java 17 | `compileSdk 37` / `targetSdk 36` / `minSdk 26`，零 Jetifier、纯 AndroidX |
| **端侧 UI 与相机** | ViewBinding · Material 3 · CameraX 1.6.2 | Edge-to-Edge 全面屏适配、动态 `CAMERA` 权限、前后镜头切换、下拉刷新与空态提示、Material 日期/时间选择器 |
| **端侧网络与存储** | OkHttp 4.12 · Gson 2.11 · Glide 4.16 · MPAndroidChart 3.1 | 原生 `HttpHelper` + `SessionManager`（`SharedPreferences + Gson`）+ 登录页动态服务器地址配置 |
| **后端服务** (`school_sign_server`) | Spring Boot · MyBatis · MySQL 8.0 | REST 接口 + 静态后台托管，支持环境变量注入配置，已修复重复签到异常 |
| **测试与工程化** | JUnit · H2 (MySQL 模式) · Docker Compose · GitHub Actions | 6 项端到端集成测试 + 云端自动构建可下载 Debug APK |

---

## 项目目录结构

```text
Android_SchoolSignAPP/
├── .github/workflows/ci.yml      # GitHub Actions：后端集成测试 + 安卓 Debug APK 自动构建
├── docker-compose.yml            # MySQL 8.0 + 后端服务一键编排（自动导入 SQL）
├── .env.example                  # 环境变量配置模板（端口、数据库密码、百度云 Key）
├── mysql/
│   └── db_school_sign.sql        # 数据库表结构与初始化测试数据
├── school_sign_server/           # Spring Boot 后端 + Layui 网页后台
│   ├── Dockerfile                # Maven + JRE 17 多阶段构建镜像
│   ├── src/main/resources/static # 网页管理后台（学生、课程、签到记录管理）
│   └── src/test/                 # H2 集成测试套件（SignApiAndWebIntegrationTest）
├── school_sign_app/              # 教师端 Android 工程（Android 16/17 适配版）
│   └── README_ANDROID17.md       # 安卓端升级改造明细
└── 人脸素材/                      # 示例测试人脸图片
```

---

## 快速开始

### 一、后端 + MySQL 一键启动（推荐 Docker Compose）

确保本机已安装 Docker Desktop / Docker Engine：

```bash
# 1. 可选：复制环境变量模板并填入你的百度智能云人脸 API Key
cp .env.example .env

# 2. 一键构建并启动 MySQL 8.0（首次自动建库导入 SQL）与 Spring Boot 后端
docker compose up -d --build
```

启动完成后：
- **网页管理后台**：浏览器打开 `http://localhost:8080/login.html`
- **默认教师测试账号**：
  - 账号：`TH001` / 密码：`123456`（张大帅）
  - 账号：`TH002` / 密码：`123456`（王小天）
- **常用运维命令**：
  - 查看日志：`docker compose logs -f server`
  - 停止服务：`docker compose down`（加 `-v` 可清空数据卷并重新执行初始化 SQL）

> **本地无 Docker 运行**：在本地 MySQL 导入 `mysql/db_school_sign.sql`，在 `school_sign_server/src/main/resources/application.yml` 或环境变量配置数据库信息后，执行 `cd school_sign_server && mvn spring-boot:run`；运行离线集成测试可执行 `mvn test`。

---

### 二、Android 客户端安装与联调

#### 方式 1：直接下载云端构建的 APK
1. 打开本仓库的 [GitHub Actions](https://github.com/GoldBiao/Android_SchoolSignAPP/actions) 页面；
2. 点击最新一次绿色的 **CI - Server Tests & Android Debug APK** 构建；
3. 在页面底部 **Artifacts** 区域下载 `school-sign-debug-apk`，解压后安装 `app-debug.apk`（支持 Android 8.0 ～ Android 16/17）。

#### 方式 2：Android Studio 本地编译
1. 使用支持 **AGP 9.2.1** 的最新版 Android Studio 打开 `school_sign_app/`；
2. 确认 Gradle JDK 设置为 **JDK 17**；
3. 等待 Gradle Sync 完成即可运行到真机或模拟器。

#### 配置服务器地址（免重新打包）
打开 App 后，在登录页点击 **「服务器地址设置」**，按运行环境填入后端地址：

| 运行环境 | 推荐填入地址 |
| :--- | :--- |
| Android 模拟器（AVD） | `http://10.0.2.2:8080/sign` |
| 局域网真机（与电脑同一 Wi-Fi） | `http://<电脑局域网IP>:8080/sign` |
| 云服务器部署 | `http://<服务器公网IP或域名>:8080/sign` |

> **说明**：不配置百度智能云 Key 时，教师登录、选课建课、课程列表、手动补签、图表统计与网页后台均可正常运行；仅“拍照人脸比对”需要有效的 `BAIDU_FACE_API_KEY` 与 `BAIDU_FACE_SECRET_KEY`。

---

## 演进路线（Roadmap）

- [x] 服务端清理重复模板、僵尸依赖与硬编码配置，修复重复签到异常并补齐 H2 集成测试
- [x] 安卓端升级 Gradle 9.4.1 / AGP 9.2.1，适配 Android 16/17（`compileSdk 37`、`targetSdk 36`）
- [x] 全量迁移 ViewBinding、CameraX 1.6.2、Material 3、OkHttp 4 与动态服务器地址配置
- [x] 接入 GitHub Actions 自动测试 + Debug APK 构建，以及 Docker Compose 一键部署
- [ ] 合并“人脸识别 + 写入签到”为服务端原子接口（以服务端时间为准防重防篡改）
- [ ] 动态课程列表接口化 + 学生头像相对路径拼接
- [ ] 服务端 JWT 鉴权 / BCrypt 密码加密 + CameraX 端侧活体检测自动抓拍
