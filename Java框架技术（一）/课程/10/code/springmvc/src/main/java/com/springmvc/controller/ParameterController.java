package com.springmvc.controller;

import com.springmvc.entity.Student;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * SpringMVC 接收参数的 N 种方式 —— springmvc 模块（注解方式）
 *
 * ============================================================
 * 【参数绑定知识点总览】
 * ============================================================
 * | # | 方式                | 典型请求                                   |
 * |---|---------------------|--------------------------------------------|
 * | 1 | @RequestParam       | /param/query?name=x&age=18                 |
 * | 2 | @PathVariable       | /param/path/1/zhangsan                     |
 * | 3 | 数组参数             | /param/array?hobby=a&hobby=b               |
 * | 4 | List 参数           | /param/list?ids=1,2,3                      |
 * | 5 | 实体自动绑定         | POST 表单 → 同名 setter 注入                |
 * | 6 | @RequestBody        | POST JSON → 实体                           |
 * | 7 | @RequestHeader      | 请求头 User-Agent                          |
 * | 8 | @CookieValue        | Cookie JSESSIONID                          |
 * | 9 | 原生 Servlet API     | HttpServletRequest / HttpSession           |
 * | 10| Map 接收             | /param/map?k1=v1&k2=v2（k1..k2..a 任意的键） |
 *
 * 【绑定规则】参数名 == 属性名 → 自动注入；类型自动转换（String → Integer/Double...）
 */
@RestController
@RequestMapping("/param")
public class ParameterController {

    /**
     * 1. @RequestParam —— 查询参数
     * - name 必传（缺了报 400）
     * - age 有 defaultValue，不传也不报错
     * - major 可空
     */
    @GetMapping("/query")
    public String query(@RequestParam String name,
                        @RequestParam(defaultValue = "18") Integer age,
                        @RequestParam(required = false) String major) {
        return "1) @RequestParam -> name=" + name + ", age=" + age + ", major=" + major;
    }

    /**
     * 2. @PathVariable —— 路径变量（REST 风格 URL）
     * {} 占位符名字必须和方法参数名一致
     */
    @GetMapping("/path/{id}/{name}")
    public String path(@PathVariable Integer id, @PathVariable String name) {
        return "2) @PathVariable -> id=" + id + ", name=" + name;
    }

    /**
     * 3. 数组参数 —— 同名参数出现多次自动绑成数组
     */
    @GetMapping("/array")
    public String array(@RequestParam String[] hobby) {
        return "3) 数组参数 -> hobby=" + Arrays.toString(hobby);
    }

    /**
     * 4. List 参数 —— 逗号分隔自动拆分（@RequestParam 不可省，否则按实体绑定处理）
     */
    @GetMapping("/list")
    public String list(@RequestParam List<Integer> ids) {
        return "4) List 参数 -> ids=" + ids;
    }

    /**
     * 5. 实体自动绑定 —— 不写任何注解
     * POST 表单（application/x-www-form-urlencoded）字段名与属性同名 → setter 注入
     */
    @PostMapping("/form")
    public String form(Student student) {
        return "5) 实体绑定 -> " + student;
    }

    /**
     * 6. @RequestBody —— 请求体 JSON → 实体
     * 需要 Jackson 依赖（mvc:annotation-driven 自动注册 MappingJackson2HttpMessageConverter）
     * Content-Type 必须是 application/json
     */
    @PostMapping("/json")
    public String json(@RequestBody Student student) {
        return "6) @RequestBody -> " + student;
    }

    /**
     * 7. @RequestHeader + 8. @CookieValue —— 请求头 / Cookie
     * JSESSIONID 设 required=false：无 Cookie 访问不报错
     */
    @GetMapping("/header")
    public String header(@RequestHeader("User-Agent") String userAgent,
                         @CookieValue(value = "JSESSIONID", required = false) String jsessionid) {
        return "7) User-Agent=" + userAgent.substring(0, Math.min(40, userAgent.length()))
                + "\n8) JSESSIONID=" + jsessionid;
    }

    /**
     * 9. 原生 Servlet API —— 直接声明即可，SpringMVC 自动传入
     */
    @GetMapping("/servlet")
    public String servlet(HttpServletRequest request, HttpSession session) {
        String name = request.getParameter("name");
        session.setAttribute("lastUser", name);
        return "9) 原生 API -> name=" + name
                + ", session.lastUser=" + session.getAttribute("lastUser");
    }

    /**
     * 10. Map 接收 —— 一次性拿到所有请求参数（适合参数不确定的场景）
     * 注意：Map 前必须加 @RequestParam，否则会被当作 Model（数据模型）
     */
    @PostMapping("/map")
    public String map(@RequestParam Map<String, String> params) {
        return "10) Map 参数 -> " + params;
    }

    // 补充：日期参数绑定 @DateTimeFormat 见 AdvanceController（四大补充知识点统一演示类）
}
