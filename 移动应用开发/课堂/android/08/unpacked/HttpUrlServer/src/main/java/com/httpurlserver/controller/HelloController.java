package com.httpurlserver.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SSM（Spring + Spring MVC）控制层：直接返回 JSON。
 * 对应原来的 HelloServlet（GET 查询串 + POST 请求体两种用法）。
 */
@RestController
public class HelloController {

    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";

    /** GET /hello-servlet?name=张三&age=25 */
    @GetMapping("/hello-servlet")
    public Map<String, Object> hello(@RequestParam(value = "name", required = false) String name,
                                     @RequestParam(value = "age", required = false) String age) {
        System.out.println("========== 收到 GET 请求 ==========");
        System.out.println("name = " + name);
        System.out.println("age  = " + age);
        System.out.println("==================================");
        return buildResult(name, age);
    }

    /** POST /hello-servlet  body: {"name":"张三","age":25} */
    @PostMapping("/hello-servlet")
    public Map<String, Object> helloPost(@RequestBody(required = false) Map<String, Object> body) {
        String name = body == null ? null : String.valueOf(body.get(KEY_NAME));
        String age = body == null ? null : String.valueOf(body.get(KEY_AGE));
        System.out.println("========== 收到 POST 请求 ==========");
        System.out.println("name = " + name);
        System.out.println("age  = " + age);
        System.out.println("===================================");
        return buildResult(body == null ? null : stringOrNull(body.get(KEY_NAME)),
                body == null ? null : stringOrNull(body.get(KEY_AGE)));
    }

    /** 统一响应体：code / message / data（data 恒为数组，方便客户端表格渲染） */
    private Map<String, Object> buildResult(String name, String age) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (name == null || age == null || name.isEmpty() || age.isEmpty()) {
            result.put("code", 400);
            result.put("message", "请传递 name 和 age 参数");
            result.put("data", new ArrayList<>());
            return result;
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        row.put("age", age);
        row.put("greeting", "欢迎你" + name + ",你已经" + age + "了");

        List<Map<String, Object>> data = new ArrayList<>();
        data.add(row);

        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    private String stringOrNull(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
