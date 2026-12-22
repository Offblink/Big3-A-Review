package com.and01.chapter07;

import android.graphics.Color;
import android.graphics.Rect;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 第七章案例：HttpURLConnection 综合示例
 *
 * 功能说明：
 * 1. GET  https://httpbin.org/get               外网示例
 * 2. GET  http://10.0.2.2:8080/hello-servlet?name=&age=     本机 SSM 服务
 * 3. POST http://10.0.2.2:8080/hello-servlet                body:{"name","age"}
 * 4. GET  http://10.0.2.2:8080/list-servlet                 本机电影列表（MyBatis 查库）
 * 5. 子线程执行网络请求，Handler 切主线程更新 UI
 * 6. 解析 JSON 后用 TableLayout 表格展示
 *
 * ⚠️ 网络编程的三大前置条件（缺一不可）：
 *   a. AndroidManifest 加 INTERNET 权限
 *   b. Android 9+ 必须设置 usesCleartextTraffic="true"（允许明文 HTTP）
 *   c. 网络请求必须放在子线程（否则 NetworkOnMainThreadException）
 */
public class HttpUrlActivity extends AppCompatActivity {

    private static final String TAG = "HttpUrlActivity";

    // ========== 三个目标接口地址 ==========
    // EXTERNAL_URL：外网公共接口（httpbin 会把你的请求参数原样返回，方便调试）
    private static final String EXTERNAL_URL = "https://httpbin.org/get";
    // HELLO_URL：本机 SSM 服务的 hello-servlet（支持 GET + POST，返回 JSON）
    // ⚠️ 10.0.2.2 是模拟器访问「宿主机 localhost」的固定地址；真机要改成电脑的局域网 IP
    private static final String HELLO_URL    = "http://10.0.2.2:8080/hello-servlet";
    // LIST_URL：本机 SSM 服务的 list-servlet（只支持 GET，返回电影列表）
    private static final String LIST_URL     = "http://10.0.2.2:8080/list-servlet";
    // UPDATE_URL：表格里改完一行后回写数据库的接口（POST JSON）
    private static final String UPDATE_URL   = "http://10.0.2.2:8080/update-movie";

    private TextView tvResult;
    private EditText etName;
    private EditText etAge;
    private Button btnGetExt;
    private Button btnGetHello;
    private Button btnGetList;
    private Button btnPostHello;
    private TableLayout tableResult;

    /**
     * Handler + Looper.getMainLooper() —— Android 线程切换的核心机制
     *
     * 为什么不用 runOnUiThread？//没有使用最传统的Thread的启动
     *   runOnUiThread 是 Activity 的方法，只有 Activity 里才能调。
     *   Handler(Looper.getMainLooper()) 任何地方都能用（包括 Service、BroadcastReceiver、
     *   甚至纯工具类），通用性更强。
     *
     * Handler 的本质：往主线程的 MessageQueue 里 post 一个 Runnable，主线程空闲时自动执行。
     */
    private final Handler mainHandler = new Handler(Looper.getMainLooper()); // 主线程的 Handler ，用于更新 UI进行线程的切换

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_http_url);

        tvResult     = findViewById(R.id.tv_http_result);
        etName       = findViewById(R.id.et_name);
        etAge        = findViewById(R.id.et_age);
        btnGetExt    = findViewById(R.id.btn_http_get_ext);
        btnGetHello  = findViewById(R.id.btn_http_get_hello);
        btnGetList   = findViewById(R.id.btn_http_get_list);
        btnPostHello = findViewById(R.id.btn_http_post_hello);
        tableResult  = findViewById(R.id.table_result);

        // ========== 四个按钮，四种请求 ==========
        // ⬇️ 现在已经不直接在子进程中直接进行请求了，而是委派给我们写好的方法 ⬇️

        btnGetExt.setOnClickListener(v -> {
            tvResult.setText("⏳ GET 请求外网中...");
            tableResult.removeAllViews();
            // 🔴 new Thread() 必须开子线程！网络请求不能在主线程执行！
            //    Android 4.0 之后主线程联网直接抛 NetworkOnMainThreadException
            //    主线程被阻塞 5 秒以上 → ANR 弹窗（App 无响应）
            new Thread(this::doHttpGetExternal).start();
        });

        btnGetHello.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String age  = etAge.getText().toString().trim();
            tvResult.setText("⏳ GET 请求 hello-servlet 中...");
            tableResult.removeAllViews();
            new Thread(() -> doHttpGetHello(name, age)).start();
        });

        btnGetList.setOnClickListener(v -> {
            tvResult.setText("⏳ GET 请求 list-servlet 中...");
            tableResult.removeAllViews();
            new Thread(this::doHttpGetList).start();
        });

        btnPostHello.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String age  = etAge.getText().toString().trim();
            tvResult.setText("⏳ POST 请求 hello-servlet 中...");
            tableResult.removeAllViews();
            new Thread(() -> doHttpPostHello(name, age)).start();
        });

        // 第 07 章第二个案例：Glide 图片加载。
        // 同一个 App 内跳转，GlideActivity 在清单里 exported="false" 照样能启动（exported 只限制"别的 App 能不能拉起我"）
        findViewById(R.id.btn_open_glide).setOnClickListener(v ->
                startActivity(new Intent(this, GlideActivity.class)));
    }

    // ============================================================
    // 1. GET 外网请求
    // ============================================================
    private void doHttpGetExternal() {
        HttpURLConnection conn = null;
        try {
            // ① new URL(urlString) 创建 URL 对象（注意：字符串 URL 必须格式正确，否则 MalformedURLException）
            URL url = new URL(EXTERNAL_URL);
            // ② openConnection() 得到连接对象（此时还没真正发起请求，只是建立了连接管道）
            conn = (HttpURLConnection) url.openConnection();

            // ③ 配置连接参数（这一步很重要，很多坑都在这里）
            conn.setRequestMethod("GET");           // 设置请求方法（默认就是 GET，POST 必须显式写）
            conn.setConnectTimeout(5000);           // 连接超时 5 秒 —— 建连阶段卡住就抛 SocketTimeoutException
            conn.setReadTimeout(5000);              // 读取超时 5 秒 —— 等服务器返回数据阶段卡住就抛 SocketTimeoutException
            conn.setRequestProperty("Accept", "application/json"); // 告诉服务器我要 JSON 格式

            // ④ getResponseCode() —— 这里才是真正发起 HTTP 请求的时刻！
            //    之前都是配置，调用这行才开始网络往返
            int responseCode = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            sb.append("🔗 GET ").append(EXTERNAL_URL).append("\n");
            sb.append("响应码: ").append(responseCode).append("\n\n");

            // ⑤ 读响应体（封装成了通用方法 readResponse，内部根据状态码分流 getInputStream / getErrorStream）
            String rawResponse = readResponse(conn, responseCode); // 获取响应码
            sb.append(rawResponse);

            // ⑥ 切主线程更新 UI —— Handler.post 把 Runnable 丢给主线程执行
            //    子线程直接操作 TextView/TableLayout 会抛 CalledFromWrongThreadException
            mainHandler.post(() -> { // 这里看似是post，实际是handler的方法名，还是get请求
                tvResult.setText(sb.toString());
                renderTable(parseJsonToTable(rawResponse));
            });

        } catch (Exception e) {
            Log.e(TAG, "GET 外网失败", e);
            mainHandler.post(() -> tvResult.setText("❌ GET 外网失败：" + e.getMessage()));
        } finally {
            // ⑦ disconnect() —— 无论成功失败都要释放连接，否则会导致连接泄漏
            if (conn != null) conn.disconnect();
        }
    }

    // ============================================================
    // 2. GET hello-servlet，参数拼查询字符串
    // ============================================================
    private void doHttpGetHello(String name, String age) {
        HttpURLConnection conn = null;
        try {
            // 🔑 URLEncoder.encode 是 GET 参数拼接的关键！
            //    中文 "张三" → "%E5%BC%A0%E4%B8%89"
            //    空格 "a b"  → "a+b" 或 "a%20"
            //    & = ? # 这些保留字符不转义，服务器解析参数时会错乱
            String query = "?name=" + URLEncoder.encode(name, "UTF-8")
                         + "&age="  + URLEncoder.encode(age,  "UTF-8"); //使用的是明码（因为是get）
            URL url = new URL(HELLO_URL + query);
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            sb.append("🔗 GET ").append(url).append("\n");
            sb.append("响应码: ").append(responseCode).append("\n\n");

            String rawResponse = readResponse(conn, responseCode);
            sb.append(rawResponse);

            mainHandler.post(() -> {
                tvResult.setText(sb.toString());
                renderTable(parseJsonToTable(rawResponse)); // 也是借用下面方法
            });

        } catch (Exception e) {
            Log.e(TAG, "GET hello 失败", e);
            mainHandler.post(() -> tvResult.setText("❌ GET hello 失败：" + e.getMessage()));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ============================================================
    // 3. POST hello-servlet，参数放 JSON 请求体
    // ============================================================
    private void doHttpPostHello(String name, String age) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(HELLO_URL);
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            // 🔑 POST 必须 setDoOutput(true)！！！
            //    不写这行，conn.getOutputStream() 会直接抛 ProtocolException
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            // 🔑 Content-Type 必须写 —— 告诉服务器请求体是什么格式
            //    如果服务器期望 application/json，你写成 application/x-www-form-urlencoded
            //    服务器就解析不到参数
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");

            // 组装 JSON 请求体（用 Gson 的 JsonObject 拼，和解析端同一套 API）
            JsonObject jsonBody = new JsonObject();
            jsonBody.addProperty("name", name);
            jsonBody.addProperty("age", age);
            String body = jsonBody.toString();   // 形如 {"name":"张三","age":"20"}

            // 🔑 try-with-resources（Java 7+ 语法糖）
            //    自动关闭 OutputStream，不会忘记 close() 导致资源泄漏
            //    os.write(body.getBytes(StandardCharsets.UTF_8)) —— 必须指定 UTF-8，
            //    否则中文字符在某些平台会用默认 GBK 编码，服务器收到乱码
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
                os.flush();
                // 注意：不需要 os.close()，try-with-resources 自动关
            }

            // 写完请求体之后再调 getResponseCode() —— 服务器这时才开始处理 POST 请求
            int responseCode = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            sb.append("📤 POST ").append(HELLO_URL).append("\n");
            sb.append("请求体: ").append(body).append("\n");
            sb.append("响应码: ").append(responseCode).append("\n\n");

            String rawResponse = readResponse(conn, responseCode);
            sb.append(rawResponse);

            mainHandler.post(() -> {
                tvResult.setText(sb.toString());
                renderTable(parseJsonToTable(rawResponse));
            });

        } catch (Exception e) {
            Log.e(TAG, "POST hello 失败", e);
            mainHandler.post(() -> tvResult.setText("❌ POST hello 失败：" + e.getMessage()));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ============================================================
    // 4. GET list-servlet，返回电影列表
    // ============================================================
    private void doHttpGetList() {
        doHttpGetList(false);
    }

    /**
     * @param silent true = 只刷新表格，不动上面的结果文本（回写成功后的静默刷新用）
     */
    private void doHttpGetList(boolean silent) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(LIST_URL);
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            sb.append("🎬 GET ").append(LIST_URL).append("\n");
            sb.append("响应码: ").append(responseCode).append("\n\n");

            String rawResponse = readResponse(conn, responseCode);
            sb.append(rawResponse);

            mainHandler.post(() -> {
                if (!silent) tvResult.setText(sb.toString());
                renderTable(parseJsonToTable(rawResponse));
            });

        } catch (Exception e) {
            Log.e(TAG, "GET list 失败", e);
            mainHandler.post(() -> {
                if (!silent) tvResult.setText("❌ GET list 失败：" + e.getMessage());
            });
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ============================================================
    // 通用：读取响应体（成功/错误分流）
    // ============================================================
    private String readResponse(HttpURLConnection conn, int responseCode) throws Exception {
        BufferedReader reader;
        // 🔑 关键分支！
        // 2xx/3xx 成功 → 用 getInputStream()
        // 4xx/5xx 失败 → 用 getErrorStream()
        //
        // ❌ 错误：状态码 404 还调 getInputStream() —— 会抛 FileNotFoundException！
        // ❌ 错误：永远只调 getInputStream() —— 服务器返回 405 时你的 App 直接 crash！

        // 这说明以2开头，成功了
        if (responseCode >= 200 && responseCode < 300) {
            reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        } else { // 否则就是失败了
            reader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
        }

        // BufferedReader + StringBuilder 逐行读取（比 byte[] 缓冲更灵活，适合文本响应）
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        return sb.toString();
    }

    // ============================================================
    // JSON → 二维字符串列表（第一行为列名）
    // 兼容 hello-servlet 和 list-servlet 的 {"code":xx,"data":[{...}]} 格式
    // 同时兼容纯数组 / 带 list 字段 / httpbin 原始对象
    // ============================================================
    private List<String[]> parseJsonToTable(String raw) {
        List<String[]> result = new ArrayList<>();
        if (raw == null || raw.isEmpty()) {
            Log.w(TAG, "原始响应为空");
            return result;
        }

        try {
            JsonArray arr = null;
            // Gson 的入口：JsonParser.parseString 把整段文本解析成 JsonElement 树
            JsonElement root = JsonParser.parseString(raw.trim());

            // 🔑 容错第一步：判断根节点是数组还是对象
            // 纯数组 [{},{}] —— 直接就是行集合
            // 对象 {"data":[...]} —— 先看业务 code，再取 data/list
            if (root.isJsonArray()) {
                arr = root.getAsJsonArray();
            } else if (root.isJsonObject()) {
                JsonObject obj = root.getAsJsonObject();

                // 🔑 业务 code 检查
                // 注意：不同后端用 code=0 或 code=200 表示成功，两个都要兼容
                if (obj.has("code") && obj.get("code").isJsonPrimitive()) {
                    int code = obj.get("code").getAsInt();
                    if (code != 0 && code != 200) {
                        String msg = obj.has("message") ? obj.get("message").getAsString()
                                : obj.has("msg") ? obj.get("msg").getAsString() : "未知错误";
                        Log.w(TAG, "业务 code=" + code + " msg=" + msg);
                    }
                }

                // 🔑 容错第二步：data → list → 整个对象 三级 fallback
                // 因为不同后端返回的字段名不统一（有的叫 data，有的叫 list）
                for (String key : new String[]{"data", "list"}) {
                    if (obj.has(key) && obj.get(key).isJsonArray()) {
                        arr = obj.getAsJsonArray(key);
                        break;
                    }
                }
                if (arr == null) {
                    // 都没有？把整个对象当一行处理（比如 httpbin 原始响应）
                    arr = new JsonArray();
                    arr.add(obj);
                }
            } else {
                Log.w(TAG, "响应不是 JSON 格式");
                return result;
            }

            if (arr.size() == 0) {
                Log.w(TAG, "数组为空");
                return result;
            }

            // 🔑 表头策略：取第一条数据的所有 key 作为列名
            // Gson 的 JsonObject 是 LinkedTreeMap，entrySet() 保持服务器返回的字段顺序
            JsonObject first = arr.get(0).getAsJsonObject();
            List<String> keys = new ArrayList<>();
            for (Map.Entry<String, JsonElement> entry : first.entrySet()) {
                keys.add(entry.getKey());
            }

            // 第一行是表头，后面每行是数据
            result.add(keys.toArray(new String[0]));
            for (JsonElement element : arr) {
                JsonObject row = element.getAsJsonObject();
                String[] values = new String[keys.size()];
                for (int j = 0; j < keys.size(); j++) {
                    // get(key) 取不到返回 null；isJsonNull() 区分 JSON 的 null 和缺失字段
                    JsonElement v = row.get(keys.get(j));
                    values[j] = (v == null || v.isJsonNull()) ? ""
                            : v.isJsonPrimitive() ? v.getAsString() : v.toString();
                }
                result.add(values);
            }
            Log.d(TAG, "解析完成，共 " + result.size() + " 行（含表头）");

        } catch (Exception e) {
            Log.e(TAG, "JSON 解析失败", e);
        }
        return result;
    }

    // ============================================================
    // 表格渲染（数据行可直接编辑：回车 / 点到别处 → 回写数据库）
    // ============================================================
    private void renderTable(List<String[]> data) {
        tableResult.removeAllViews();
        if (data == null || data.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("(无表格数据)");
            empty.setPadding(16, 16, 16, 16);
            empty.setTextColor(Color.GRAY);
            tableResult.addView(empty);
            return;
        }

        // 第 0 行是表头：它的内容就是字段名，回写时按"列号 → 字段名"拼 JSON
        List<String> keys = new ArrayList<>();
        for (String key : data.get(0)) keys.add(key);

        for (int i = 0; i < data.size(); i++) {
            TableRow row = new TableRow(this);
            // 🔑 i == 0 是表头行，给个橙色底 #FFE0B2 做视觉区分
            row.setBackgroundColor(i == 0 ? Color.parseColor("#FFE0B2") : Color.WHITE);

            String[] cells = data.get(i);
            RowState state = null;
            if (i > 0) {
                // 记录这一行的"已保存快照"，失焦时对比，没改就不发请求
                state = new RowState();
                state.keys = keys;
                state.values = cells.clone();
                try {
                    state.id = Integer.parseInt(cells[0].trim());
                } catch (Exception e) {
                    state.id = -1;
                }
                // hello-servlet 的行没有 id（不是数据库行），但含 name/age：
                // 改这两个参数 = 重新发一次 GET 请求，服务端会算出新的 greeting
                state.helloMode = state.id < 0 && keys.contains("name") && keys.contains("age");
                row.setTag(state);
            }

            for (int j = 0; j < cells.length; j++) {
                // 只有数据库行的第 0 列（id）是主键、不许改；
                // hello 行没有 id，第 0 列就是 name 参数，照样能改
                boolean idColumn = state != null && state.id >= 0 && j == 0;
                boolean editable = i > 0 && state != null && !idColumn
                        && (state.id >= 0 || (state.helloMode && !"greeting".equals(keys.get(j))));

                if (!editable) {
                    // 表头 / id 列 / 不可写的行：只读
                    TextView tv = new TextView(this);
                    tv.setText(cells[j]);
                    tv.setPadding(8, 10, 8, 10);
                    tv.setGravity(Gravity.CENTER);
                    tv.setTextColor(i == 0 ? Color.BLACK : Color.parseColor("#333333"));
                    tv.setTextSize(13);
                    row.addView(tv);
                } else {
                    EditText et = new EditText(this);
                    et.setText(cells[j]);
                    et.setTextSize(12);
                    et.setSingleLine(true);
                    et.setImeOptions(EditorInfo.IME_ACTION_DONE);
                    et.setGravity(Gravity.CENTER);
                    et.setTextColor(Color.parseColor("#333333"));
                    et.setBackgroundColor(Color.parseColor("#FFFDE7"));  // 淡黄底 = 这一格能改
                    et.setPadding(6, 8, 6, 8);

                    final RowState rowState = state;
                    // 🔑 失焦即提交：按回车、点空白处、点到别的单元格都会走到这里
                    et.setOnFocusChangeListener((v, hasFocus) -> {
                        if (!hasFocus) commitRow(row, rowState);
                    });
                    // 软键盘右下角变成"完成"，按下先收起键盘再清焦点（清焦点会触发提交）
                    et.setOnEditorActionListener((v, actionId, event) -> {
                        if (actionId == EditorInfo.IME_ACTION_DONE) {
                            hideKeyboard();
                            v.clearFocus();
                            return true;
                        }
                        return false;
                    });
                    row.addView(et);
                }
            }

            tableResult.addView(row);

            // 行与行之间加一条 1px 的灰色分割线
            if (i < data.size() - 1) {
                View divider = new View(this);
                TableLayout.LayoutParams lp = new TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT, 1);
                divider.setLayoutParams(lp);
                divider.setBackgroundColor(Color.LTGRAY);
                tableResult.addView(divider);
            }
        }
    }

    /** 一行数据的快照：id + 列名 + 上次保存的单元格值 */
    private static class RowState {
        int id = -1;
        boolean helloMode;          // true = 这不是数据库行，改完重新请求 hello-servlet
        List<String> keys = new ArrayList<>();
        String[] values;
    }

    /** 收集这一行当前的文本，和快照比对，变了才提交 */
    private void commitRow(TableRow row, RowState state) {
        if (state == null || state.values == null) return;
        if (state.id < 0 && !state.helloMode) return;   // 既没有 id 也不是 hello 行 → 无处可写

        String[] now = new String[row.getChildCount()];
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            now[i] = child instanceof TextView ? ((TextView) child).getText().toString() : "";
        }
        if (Arrays.equals(now, state.values)) {
            return;   // 内容没变，不发请求
        }
        if (state.helloMode) {
            sendHelloUpdate(state, now);
        } else {
            sendUpdate(state, now);
        }
    }

    /** hello 表：把改后的 name/age 重新发给服务端，greeting 由服务端重算 */
    private void sendHelloUpdate(RowState state, String[] values) {
        String name = "";
        String age = "";
        for (int j = 0; j < state.keys.size() && j < values.length; j++) {
            if ("name".equals(state.keys.get(j))) name = values[j];
            else if ("age".equals(state.keys.get(j))) age = values[j];
        }
        state.values = values.clone();
        tvResult.setText("⏳ 已修改，正在用新参数重新请求 hello-servlet …");
        final String fName = name;
        final String fAge = age;
        new Thread(() -> doHttpGetHello(fName, fAge)).start();
    }

    /** POST /update-movie，把整行写进数据库；成功后静默刷新表格 */
    private void sendUpdate(RowState state, String[] values) {
        tvResult.setText("⏳ 正在回写 id=" + state.id + " …");
        final String[] snapshot = values.clone();

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                // 用 Gson 拼请求体：{"id":1,"title":"...","year":"...","rating":"...","genre":"..."}
                JsonObject body = new JsonObject();
                body.addProperty("id", state.id);
                for (int j = 1; j < state.keys.size() && j < snapshot.length; j++) {
                    body.addProperty(state.keys.get(j), snapshot[j]);
                }

                URL url = new URL(UPDATE_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }

                int responseCode = conn.getResponseCode();
                String raw = readResponse(conn, responseCode);

                mainHandler.post(() -> {
                    state.values = snapshot;   // 记住已保存的值，避免重复提交
                    tvResult.setText("💾 已回写数据库 id=" + state.id + "\n请求体: " + body
                            + "\n响应码: " + responseCode + "\n\n" + raw);
                    // 静默重拉列表：表格里显示的就是数据库里的真值（证明写进去了）
                    new Thread(() -> doHttpGetList(true)).start();
                });

            } catch (Exception e) {
                Log.e(TAG, "回写失败", e);
                mainHandler.post(() -> tvResult.setText("❌ 回写失败：" + e.getMessage()));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    /**
     * 点击表格外的空白区域时主动清焦点 —— 否则 Android 不会自动让 EditText 失焦，
     * "点空白处回写"就失效了。
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View focused = getCurrentFocus();
            if (focused instanceof EditText) {
                Rect rect = new Rect();
                focused.getGlobalVisibleRect(rect);
                if (!rect.contains((int) ev.getRawX(), (int) ev.getRawY())) {
                    focused.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
}