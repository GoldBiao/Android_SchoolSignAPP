# school_sign_server（精简优化版）

## 本次清理与优化项

1. **删除冗余静态资源**：移除了与 `src/main/resources/static/` 完全重复的 `src/main/resources/templates/` 目录。
2. **清理僵尸依赖与无用配置**：
   - 从 `pom.xml` 移除未使用的 `spring-boot-starter-data-redis`、`spring-boot-starter-thymeleaf`、`nekohtml` 以及重复的 3 个 `pagehelper` 依赖；改为 `jar` 打包并更新阿里云 HTTPS Maven 仓库。
   - 删除无用的 `PageHelperConfig.java`，清理 `AppController.java` 中未被任何端调用的 `/getAllTercher`、`/delTercher`、`/faceCheck` 接口。
3. **消除硬编码与修复配置 Bug**：
   - 修复 `application.yml` 中 `map-underscore-to-camel-cas` 拼写错误为 `map-underscore-to-camel-case`。
   - 上传目录从硬编码 `D:\demo\res\` 改为跨平台配置 `web.upload-path`（默认 `./uploads`，支持环境变量 `UPLOAD_PATH`），并防止文件名路径穿越。
   - 百度智能云 `api-key` / `secret-key` / `group-id` 外置到 `application.yml`（支持环境变量 `BAIDU_FACE_API_KEY`、`BAIDU_FACE_SECRET_KEY`、`BAIDU_FACE_GROUP_ID`），并在 `AuthService` 中加入 `access_token` 内存缓存。
   - `static/contance.js` 改用 `window.location.origin` 动态拼接，不再写死局域网 IP。
4. **清理网页端遗留垃圾**：移除 `addStudent.html` 和 `terinfo.html` 中的 Google AdSense 广告标签，将失效的 `http://t.cn/RCzsdCq` 默认头像替换为本地 `img/sss.jpg`。

## 本地运行说明

1. 导入原仓库中的 `mysql/db_school_sign.sql` 到 MySQL，并在 `src/main/resources/application.yml`（或环境变量 `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`）中配置数据库连接。
2. 在 `application.yml`（或环境变量 `BAIDU_FACE_API_KEY` / `BAIDU_FACE_SECRET_KEY`）中填入你的百度智能云人脸识别应用密钥。
3. 使用 JDK 8 运行 `mvn spring-boot:run`（或在 IDEA 中运行 `BaseApplication`），浏览器访问 `http://localhost:8080/login.html` 即可。
