package com.example.unappspring.controller;

import com.example.unappspring.model.ApiResult;
import com.example.unappspring.model.PageResult;
import com.example.unappspring.model.User;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 全部演示接口，统一前缀 /api。
 * 不连数据库，用户列表用内存集合模拟，编辑后即时生效（服务重启会还原）。
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    /** 内存模拟数据：线程安全集合，支持前端编辑后回写 */
    private static final List<User> USERS = new CopyOnWriteArrayList<>(initialUsers());

    /**
     * 统一的命令行打印：每次收到请求就在 IDEA 控制台显示接口名和参数，
     * 方便观察前端到底发了什么过来。用 ASCII 画框避免中文乱码。
     */
    private void logReceive(String api, String detail) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        System.out.println("==================================================");
        System.out.println("[" + time + "] 收到请求 -> " + api);
        if (detail != null && !detail.isEmpty()) {
            System.out.println("  " + detail);
        }
        System.out.println("==================================================");
    }

    private static List<User> initialUsers() {
        List<User> list = new ArrayList<>();
        String[][] rows = {
                {"1", "张三", "24", "男", "北京", "13800000001"},
                {"2", "李娜", "28", "女", "上海", "13800000002"},
                {"3", "王强", "32", "男", "广州", "13800000003"},
                {"4", "赵敏", "26", "女", "深圳", "13800000004"},
                {"5", "陈杰", "35", "男", "杭州", "13800000005"},
                {"6", "刘洋", "29", "女", "成都", "13800000006"},
                {"7", "周涛", "41", "男", "武汉", "13800000007"},
                {"8", "吴芳", "23", "女", "南京", "13800000008"},
                {"9", "郑浩", "37", "男", "西安", "13800000009"},
                {"10", "孙丽", "31", "女", "苏州", "13800000010"},
                {"11", "马超", "27", "男", "天津", "13800000011"},
                {"12", "朱婷", "30", "女", "重庆", "13800000012"}
        };
        for (String[] r : rows) {
            list.add(new User(Integer.parseInt(r[0]), r[1], Integer.parseInt(r[2]), r[3], r[4], r[5]));
        }
        return list;
    }

    /** 健康检查：启动后浏览器打开 http://localhost:8080/api/health 验证后台可用 */
    @GetMapping("/health")
    public ApiResult<String> health() {
        logReceive("健康检查 GET /api/health", "无参数");
        return ApiResult.ok("UniappSpring 运行中，时间：" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    /**
     * 功能 1：发送接收单值数据（GET）。
     * 前端 URL: /api/single?value=hello
     */
    @GetMapping("/single")
    public ApiResult<Map<String, Object>> getSingle(@RequestParam String value) {
        logReceive("单值接收 GET /api/single", "value = " + value);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("value", value);                 // 原样回显
        data.put("length", value.length());       // 服务端加工：字符长度
        data.put("upper", value.toUpperCase());   // 服务端加工：转大写
        data.put("serverTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        return ApiResult.ok(data);
    }

    /**
     * 功能 1b：发送接收单值数据（POST，JSON body）。
     * 前端 body: {"value":"hello"}
     */
    @PostMapping("/single")
    public ApiResult<Map<String, Object>> postSingle(@RequestBody Map<String, Object> body) {
        Object raw = body.get("value");
        String value = raw == null ? "" : String.valueOf(raw);
        logReceive("单值接收 POST /api/single", "请求体 body = " + body + "，解析出 value = " + value);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("value", value);
        data.put("length", value.length());
        data.put("upper", value.toUpperCase());
        data.put("method", "POST");
        return ApiResult.ok(data);
    }

    /**
     * 功能 2：接收集合数据。
     * 前端 GET /api/users -> data 是 User 数组
     */
    @GetMapping("/users")
    public ApiResult<List<User>> listUsers() {
        logReceive("集合接收 GET /api/users", "无参数，返回 " + USERS.size() + " 条用户数据");
        return ApiResult.ok(new ArrayList<>(USERS));
    }

    /**
     * 功能 3：表格分页。
     * 前端 GET /api/users/page?page=1&pageSize=5
     */
    @GetMapping("/users/page")
    public ApiResult<PageResult<User>> pageUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int pageSize) {
        logReceive("分页查询 GET /api/users/page", "page = " + page + "，pageSize = " + pageSize);
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 5;
        int total = USERS.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;
        int from = Math.min((page - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);
        List<User> rows = USERS.subList(from, to).stream()
                .map(u -> new User(u.getId(), u.getName(), u.getAge(), u.getGender(), u.getCity(), u.getPhone()))
                .collect(Collectors.toList());
        return ApiResult.ok(new PageResult<>(rows, total, page, pageSize, totalPages));
    }

    /**
     * 功能 3b：表格行编辑保存。
     * 前端 POST /api/users/update，body 是完整 User JSON。
     * 按 id 在内存里替换，返回更新后的对象。
     */
    @PostMapping("/users/update")
    public ApiResult<User> updateUser(@RequestBody User user) {
        logReceive("行编辑保存 POST /api/users/update",
                "id=" + user.getId() + "，name=" + user.getName() + "，age=" + user.getAge()
                        + "，gender=" + user.getGender() + "，city=" + user.getCity() + "，phone=" + user.getPhone());
        if (user.getId() == null) {
            return ApiResult.fail("id 不能为空");
        }
        for (int i = 0; i < USERS.size(); i++) {
            if (Objects.equals(USERS.get(i).getId(), user.getId())) {
                USERS.set(i, user);
                return ApiResult.ok(user);
            }
        }
        return ApiResult.fail("未找到 id=" + user.getId() + " 的用户");
    }

    /**
     * 功能 3c：新增一行（演示表格数据来自后台）。
     * 前端 POST /api/users/add，body 是 User JSON（id 可省略，自动生成）。
     */
    @PostMapping("/users/add")
    public ApiResult<User> addUser(@RequestBody User user) {
        logReceive("新增行 POST /api/users/add",
                "name=" + user.getName() + "，age=" + user.getAge() + "，city=" + user.getCity());
        int maxId = USERS.stream().mapToInt(u -> u.getId() == null ? 0 : u.getId()).max().orElse(0);
        if (user.getId() == null || user.getId() <= 0) {
            user.setId(maxId + 1);
        }
        USERS.add(user);
        return ApiResult.ok(user);
    }
}
