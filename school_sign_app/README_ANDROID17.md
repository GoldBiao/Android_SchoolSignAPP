# school_sign_app — Android 16 / 17 升级说明

本项目已完成现代化适配改造，可直接用最新 Android Studio 打开并在 Android 16 (API 36) / Android 17 (API 37) 设备上运行。

## 核心改动清单

1. **构建链升级（适配 Android 16/17）**
   - Gradle Wrapper: `7.5` → `9.4.1`
   - Android Gradle Plugin (AGP): `7.4.2` → `9.2.1`
   - `compileSdk`: `33` → `37` (Android 17)
   - `targetSdk`: `31` → `36` (Android 16，满足当前 Google Play 要求并完全兼容 Android 17)
   - `minSdk`: `30` → `26` (兼容 Android 8.0+，无需 MultiDex)
   - Java 编译版本: `JavaVersion.VERSION_17`
   - 彻底移除 `jcenter()` 与 `android.enableJetifier=true`，全部依赖原生 AndroidX。

2. **ButterKnife → ViewBinding（全量 15 个界面类）**
   - 移除 `butterknife` 与 `butterknife-compiler` 及老旧 `android-apt`。
   - `BaseActivity<VB>` 与 `BaseFragment<VB>` 统一泛型接入 `ViewBinding`，并内置 `EdgeToEdge.enable(this)` + `WindowInsets` 适配 Android 15/16/17 强制全面屏。
   - 消除全部 `switch (view.getId())` 非 `final` 常量冲突。

3. **Camera1 → CameraX 1.6.2 + 动态相机权限**
   - 删除整个废弃的 `camera/` 目录（5 个 Camera1 类）。
   - `SignAct` 接入 `ActivityResultContracts.RequestPermission()` 动态申请 `CAMERA` 权限。
   - 使用 CameraX `1.6.2`（`PreviewView` + `ProcessCameraProvider` + `ImageCapture`），支持内存直出 `ImageProxy.toBitmap()` + 自动方向校正，并新增右上角“切换镜头”按钮；识别后直接重置按钮，不再粗暴销毁重启 Activity。

4. **清理僵尸依赖与老旧 Support 库**
   - 移除 `support:appcompat-v7`、`support:design`、`support:multidex`、`phoenix`、`YCVideoPlayerLib`、`agentweb`、`Android-PickerView`、`zhy:okhttputils`、`BaseRecyclerViewAdapterHelper 2.9.30`、`youth.banner 1.4.10`。
   - 新增轻量原生 `HttpHelper`（OkHttp 4.12）、纯 AndroidX `SimpleAdapter`、`ViewPager2` 轮播图；补齐原先隐式依赖第三方库的 `dimens.xml` 与 `colors.xml` 资源，防止资源链接报错。
   - 精简 `AndroidManifest.xml` 权限（仅保留 `INTERNET`、`ACCESS_NETWORK_STATE`、`CAMERA`），所有内部 Activity 显式声明 `android:exported="false"`。

5. **动态服务器地址设置**
   - 登录页新增“服务器地址设置”入口，可将后端 IP/端口保存至 `SharedPreferences`，切换 Wi-Fi 时无需重新打包 APK。

## 运行步骤

1. 使用支持 AGP 9.2+ 的 Android Studio 打开 `school_sign_app` 目录。
2. 确认 Gradle JDK 设置为 **JDK 17**（Settings → Build, Execution, Deployment → Build Tools → Gradle）。
3. 等待 Gradle Sync 完成，连接 Android 真机或模拟器运行。
4. 在登录页点击 **“服务器地址设置”**，填入后端服务地址（例如模拟器填 `http://10.0.2.2:8080/sign`，局域网真机填电脑 IP 如 `http://192.168.x.x:8080/sign`）。
