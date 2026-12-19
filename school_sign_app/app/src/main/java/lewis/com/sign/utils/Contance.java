package lewis.com.sign.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import lewis.com.sign.base.DemoApplication;

/**
 * 后端接口地址配置（支持在登录页或设置页动态修改服务器地址，无需重新打包 APK）
 */
public class Contance {

    private static final String PREF_NAME = "sign_server_config";
    private static final String KEY_BASE_URL = "base_url";
    public static final String DEFAULT_BASE_URL = "http://192.168.158.192:8080/sign";

    public static String getBaseUrl() {
        Context ctx = DemoApplication.getAppContext();
        if (ctx == null) {
            return DEFAULT_BASE_URL;
        }
        SharedPreferences sp = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String saved = sp.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (TextUtils.isEmpty(saved)) {
            return DEFAULT_BASE_URL;
        }
        return saved.endsWith("/") ? saved.substring(0, saved.length() - 1) : saved;
    }

    public static void setBaseUrl(String baseUrl) {
        Context ctx = DemoApplication.getAppContext();
        if (ctx == null || TextUtils.isEmpty(baseUrl)) {
            return;
        }
        String normalized = baseUrl.trim();
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BASE_URL, normalized)
                .apply();
    }

    public static String getLoginUrl() {
        return getBaseUrl() + "/login";
    }

    public static String getAddKechengUrl() {
        return getBaseUrl() + "/addKecheng";
    }

    public static String getAllKechengByTidUrl() {
        return getBaseUrl() + "/getAllKechengByTid";
    }

    public static String getAllStudentRecordByKnameUrl() {
        return getBaseUrl() + "/getAllStudentRecordBYKname";
    }

    public static String getTeacherInfoUrl() {
        return getBaseUrl() + "/getTercherInfo";
    }

    public static String getUpTeacherUrl() {
        return getBaseUrl() + "/upTercher";
    }

    public static String getAddRecordUrl() {
        return getBaseUrl() + "/addRecord";
    }

    public static String getAllStudentRecordByKidUrl() {
        return getBaseUrl() + "/getAllStudentRecordBYKid";
    }

    public static String getFaceCheckBase64Url() {
        return getBaseUrl() + "/faceCheckBase64";
    }

    public static String getUploadPicUrl() {
        return getBaseUrl() + "/upload";
    }
}
