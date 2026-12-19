package com.lewis.base.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static String apiKey;
    private static String secretKey;
    private static String groupId = "sign";

    private static volatile String cachedToken;
    private static volatile long tokenExpireAtMs = 0L;

    @Value("${baidu.face.api-key:}")
    private String configuredApiKey;

    @Value("${baidu.face.secret-key:}")
    private String configuredSecretKey;

    @Value("${baidu.face.group-id:sign}")
    private String configuredGroupId;

    @PostConstruct
    public void init() {
        apiKey = configuredApiKey;
        secretKey = configuredSecretKey;
        groupId = (configuredGroupId == null || configuredGroupId.trim().isEmpty()) ? "sign" : configuredGroupId.trim();
    }

    public static String getAuth() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpireAtMs) {
            return cachedToken;
        }
        synchronized (AuthService.class) {
            if (cachedToken != null && System.currentTimeMillis() < tokenExpireAtMs) {
                return cachedToken;
            }
            return getAuth(apiKey, secretKey);
        }
    }

    public static String getAuth(String ak, String sk) {
        String getAccessTokenUrl = "https://aip.baidubce.com/oauth/2.0/token?"
                + "grant_type=client_credentials"
                + "&client_id=" + ak
                + "&client_secret=" + sk;
        try {
            URL realUrl = new URL(getAccessTokenUrl);
            HttpURLConnection connection = (HttpURLConnection) realUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            StringBuilder result = new StringBuilder();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    result.append(line);
                }
            }

            JSONObject jsonObject = JSON.parseObject(result.toString());
            String accessToken = jsonObject.getString("access_token");
            Long expiresIn = jsonObject.getLong("expires_in");
            if (accessToken != null && !accessToken.isEmpty()) {
                cachedToken = accessToken;
                long ttlMs = (expiresIn != null ? expiresIn : 3600L) * 1000L;
                // 提前 5 分钟刷新 token
                tokenExpireAtMs = System.currentTimeMillis() + Math.max(ttlMs - 300_000L, 60_000L);
            }
            return accessToken;
        } catch (Exception e) {
            log.error("获取百度智能云 access_token 失败，请检查 baidu.face.api-key / secret-key 配置", e);
        }
        return null;
    }

    public static String add(String uid, String img, String userInfo) {
        String url = "https://aip.baidubce.com/rest/2.0/face/v3/faceset/user/add";
        return postFaceRequest(url, uid, img, userInfo);
    }

    public static String faceUpdate(String uid, String img, String userInfo) {
        String url = "https://aip.baidubce.com/rest/2.0/face/v3/faceset/user/update";
        return postFaceRequest(url, uid, img, userInfo);
    }

    private static String postFaceRequest(String url, String uid, String img, String userInfo) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("image", img);
            map.put("group_id", groupId);
            map.put("user_id", uid);
            map.put("user_info", userInfo);
            map.put("liveness_control", "NONE");
            map.put("image_type", "BASE64");
            map.put("quality_control", "NONE");

            String param = JSON.toJSONString(map);
            String accessToken = getAuth();
            String result = HttpUtil.post(url, accessToken, "application/json", param);
            log.info("百度云人脸接口返回: {}", result);
            return result;
        } catch (Exception e) {
            log.error("调用百度云人脸接口失败: {}", url, e);
        }
        return null;
    }

    public static String faceSearch(String img) {
        String url = "https://aip.baidubce.com/rest/2.0/face/v3/search";
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("image", img);
            map.put("group_id_list", groupId);
            map.put("liveness_control", "NONE");
            map.put("image_type", "BASE64");
            map.put("quality_control", "NONE");

            String param = JSON.toJSONString(map);
            String accessToken = getAuth();
            String result = HttpUtil.post(url, accessToken, "application/json", param);
            log.info("百度云人脸搜索返回: {}", result);
            return result;
        } catch (Exception e) {
            log.error("调用百度云人脸搜索失败", e);
        }
        return null;
    }
}
