package com.employeedir.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 与 SSM 服务端通信的唯一入口。
 *
 * 全链路都在子线程（ExecutorService）里跑，回调统一 post 回主线程 —— 主线程只碰 UI。
 * 统一封装 {"code":200,"message":"success","data":...}：code != 200 一律当失败。
 */
public final class Api {

    private static final String TAG = "Api";

    /**
     * 10.0.2.2 = 模拟器访问宿主机的固定地址；真机改成电脑的局域网 IP。
     * 服务端以 /employeedir 上下文部署在 8080 的便携 Tomcat 上。
     */
    public static final String BASE = "http://10.0.2.2:8080/employeedir";

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Gson GSON = new Gson();

    private Api() {
    }

    /** 回调：两个方法都在主线程执行 */
    public interface Cb<T> {
        void ok(T data);

        void fail(String message);
    }

    public static void list(Cb<List<Employee>> cb) {
        request("GET", "/api/emps", null, new TypeToken<List<Employee>>() {
        }.getType(), cb);
    }

    public static void get(int id, Cb<Employee> cb) {
        request("GET", "/api/emp/" + id, null, Employee.class, cb);
    }

    public static void create(Employee employee, Cb<Employee> cb) {
        request("POST", "/api/emp", GSON.toJson(employee), Employee.class, cb);
    }

    public static void update(Employee employee, Cb<Employee> cb) {
        request("PUT", "/api/emp/" + employee.getId(), GSON.toJson(employee), Employee.class, cb);
    }

    public static void delete(int id, Cb<Void> cb) {
        request("DELETE", "/api/emp/" + id, null, null, cb);
    }

    /** 头像相对路径 → 完整 URL（库里存 avatars/xxx.png） */
    public static String absolute(String relative) {
        if (relative == null || relative.isEmpty()) return "";
        if (relative.startsWith("http://") || relative.startsWith("https://")) return relative;
        return BASE + (relative.startsWith("/") ? relative : "/" + relative);
    }

    // ================= 内部 =================

    private static <T> void request(final String method, final String path,
                                    final String body, final Type dataType, final Cb<T> cb) {
        POOL.execute(() -> {
            try {
                Response response = http(method, path, body);
                JsonObject envelope;
                try {
                    envelope = JsonParser.parseString(response.body).getAsJsonObject();
                } catch (Exception parseError) {
                    // Tomcat 正在重启/上下文正在部署时返回的是 HTML 错误页，不是 JSON
                    postFail(cb, "服务端返回非 JSON（HTTP " + response.status + "），可能正在重启，稍后重试");
                    return;
                }
                int code = envelope.has("code") ? envelope.get("code").getAsInt() : -1;
                String message = envelope.has("message") ? envelope.get("message").getAsString() : "未知错误";
                if (code != 200) {
                    postFail(cb, message);
                    return;
                }
                T data = null;
                if (dataType != null && envelope.has("data") && !envelope.get("data").isJsonNull()) {
                    data = GSON.fromJson(envelope.get("data"), dataType);
                }
                final T result = data;
                MAIN.post(() -> cb.ok(result));
            } catch (Exception e) {
                Log.e(TAG, method + " " + path + " 失败", e);
                postFail(cb, friendly(e));
            }
        });
    }

    private static <T> void postFail(final Cb<T> cb, final String message) {
        MAIN.post(() -> cb.fail(message));
    }

    /** HTTP 原始响应：状态码 + 响应体（4xx/5xx 也可能是 HTML 错误页） */
    private static final class Response {
        final int status;
        final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }

    private static Response http(String method, String path, String body) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE + path);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Accept", "application/json");

            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            }

            int status = conn.getResponseCode();
            // 2xx 走 getInputStream；4xx/5xx 必须走 getErrorStream，否则直接抛 FileNotFoundException
            InputStream in = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (in == null) throw new IllegalStateException("HTTP " + status + " 且无响应体");

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            Log.d(TAG, method + " " + path + " -> " + status);
            return new Response(status, sb.toString());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String friendly(Exception e) {
        if (e instanceof ConnectException) return "连不上服务端";
        if (e instanceof SocketTimeoutException) return "请求超时";
        if (e instanceof java.net.UnknownHostException) return "地址解析失败：" + e.getMessage();
        return e.getClass().getSimpleName() + "：" + e.getMessage();
    }
}

