package lewis.com.sign.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;

import lewis.com.sign.bean.Login;

/**
 * 基于 SharedPreferences + Gson 的类型安全登录态管理（替代老旧 Java 序列化 ACache）
 */
public final class SessionManager {

    private static final String PREF_NAME = "sign_user_session";
    private static final String KEY_USER_JSON = "user_json";
    private static final Gson GSON = new Gson();

    private SessionManager() {
    }

    public static void saveUser(@NonNull Context context, @NonNull Login.DataBean user) {
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        com.google.gson.JsonObject obj = GSON.toJsonTree(user).getAsJsonObject();
        obj.remove("pwd");
        sp.edit().putString(KEY_USER_JSON, obj.toString()).apply();
    }

    @Nullable
    public static Login.DataBean getUser(@Nullable Context context) {
        if (context == null) {
            return null;
        }
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = sp.getString(KEY_USER_JSON, null);
        if (TextUtils.isEmpty(json)) {
            return null;
        }
        try {
            return GSON.fromJson(json, Login.DataBean.class);
        } catch (Exception e) {
            clear(context);
            return null;
        }
    }

    public static void clear(@Nullable Context context) {
        if (context == null) {
            return;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
