package lewis.com.sign.utils;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * 基于原生 OkHttp 4 的轻量网络请求封装，回调自动切回主线程。
 */
public final class HttpHelper {

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build();

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private HttpHelper() {
    }

    public interface StringCallback {
        void onSuccess(@NonNull String response);

        void onError(@NonNull Exception e);
    }

    public static void postForm(@NonNull String url,
                                @Nullable Map<String, String> params,
                                @NonNull StringCallback callback) {
        FormBody.Builder formBuilder = new FormBody.Builder();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                formBuilder.add(entry.getKey(), entry.getValue() == null ? "" : entry.getValue());
            }
        }
        Request request = new Request.Builder()
                .url(url)
                .post(formBuilder.build())
                .build();

        CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                MAIN_HANDLER.post(() -> callback.onError(e));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (ResponseBody body = response.body()) {
                    if (!response.isSuccessful() || body == null) {
                        IOException err = new IOException("HTTP " + response.code());
                        MAIN_HANDLER.post(() -> callback.onError(err));
                        return;
                    }
                    String text = body.string();
                    MAIN_HANDLER.post(() -> callback.onSuccess(text));
                } catch (Exception e) {
                    MAIN_HANDLER.post(() -> callback.onError(e));
                }
            }
        });
    }
}
