package com.springmvc.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * SpringMVC Controller 示例 —— springmvc 模块（重建中）
 *
 * ==========================================
 * 【核心知识点】
 * ==========================================
 *
 * 1. @RestController = @Controller + @ResponseBody
 *    方法返回值直接写入响应体（JSON/字符串），不再走视图解析器
 *
 * 2. @RequestMapping("/student")
 *    类级别路径前缀：本类所有方法的 URL 都以 /student 开头
 *
 * 3. 常用参数绑定注解：
 *    @RequestParam  → ?name=xxx 查询参数
 *    @PathVariable   → /detail/{id} 路径变量
 *    （实体绑定 → POST 表单/JSON，待 Service 层重建后补充）
 *
 * 4. 当前为纯内存 Mock 数据，Service/Mapper 层重建后替换为数据库查询
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    /**
     * GET /student/hello —— 最简单的入门接口
     */
    @GetMapping("/hello")
    public String hello() {
        return "SpringMVC Controller is running";
    }

    /**
     * GET /student/list?major=CS —— @RequestParam 查询参数绑定
     * major 可不传（required=false，默认 null 返回全部）
     */
    @GetMapping("/list")
    public List<String> list(@RequestParam(required = false) String major) {
        List<String> all = new ArrayList<>();
        all.add("zhangsan / CS / 90.0");
        all.add("lisi / Math / 85.5");
        all.add("wangwu / CS / 78.0");
        if (major == null || major.isEmpty()) {
            return all;
        }
        List<String> filtered = new ArrayList<>();
        for (String s : all) {
            if (s.contains(major)) {
                filtered.add(s);
            }
        }
        return filtered;
    }

    /**
     * GET /student/detail/{id} —— @PathVariable 路径变量绑定
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Integer id) {
        return "student id = " + id + "（Service 层重建后返回完整学生信息）";
    }
}
