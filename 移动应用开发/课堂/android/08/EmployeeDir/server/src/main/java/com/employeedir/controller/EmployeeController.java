package com.employeedir.controller;

import com.employeedir.entity.Employee;
import com.employeedir.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工通讯录 REST 接口（统一封装 {"code":200,"message":"success","data":...}）
 *
 * GET    /api/emps        全部员工
 * GET    /api/emp/{id}    单个员工
 * POST   /api/emp         新增
 * PUT    /api/emp/{id}    整行更新（表格失焦回写走这条）
 * DELETE /api/emp/{id}    删除
 *
 * 说明：业务错误一律 HTTP 200 + code 非 200，客户端只判 envelope 里的 code。
 */
@RestController
@RequestMapping("/api")
public class EmployeeController {

    @Autowired
    private EmployeeMapper employeeMapper;

    @GetMapping("/emps")
    public Map<String, Object> list() {
        List<Employee> employees = employeeMapper.selectAll();
        System.out.println("========== 收到 GET /api/emps ==========");
        System.out.println("返回员工数量: " + employees.size());

        List<Map<String, Object>> data = new ArrayList<>();
        for (Employee employee : employees) {
            data.add(toMap(employee));
        }
        return ok(data);
    }

    @GetMapping("/emp/{id}")
    public Map<String, Object> get(@PathVariable("id") int id) {
        Employee employee = employeeMapper.selectById(id);
        System.out.println("========== 收到 GET /api/emp/" + id + " ==========");
        if (employee == null) {
            return fail(404, "id=" + id + " 不存在");
        }
        return ok(toMap(employee));
    }

    @PostMapping("/emp")
    public Map<String, Object> create(@RequestBody(required = false) Employee body) {
        System.out.println("========== 收到 POST /api/emp ==========");
        if (body == null) {
            return fail(400, "请求体为空，需要 JSON 员工对象");
        }
        body.setName(trimToEmpty(body.getName()));
        if (body.getName().isEmpty()) {
            return fail(400, "姓名不能为空");
        }
        fillDefaults(body);
        body.setInitial(normalizeInitial(body.getInitial(), body.getName()));

        int rows = employeeMapper.insert(body);
        System.out.println("插入行数: " + rows + " 新 id=" + body.getId());

        Employee saved = employeeMapper.selectById(body.getId());
        return ok(toMap(saved == null ? body : saved));
    }

    @PutMapping("/emp/{id}")
    public Map<String, Object> update(@PathVariable("id") int id,
                                      @RequestBody(required = false) Employee body) {
        System.out.println("========== 收到 PUT /api/emp/" + id + " ==========");
        if (body == null) {
            return fail(400, "请求体为空，需要 JSON 员工对象");
        }
        body.setName(trimToEmpty(body.getName()));
        if (body.getName().isEmpty()) {
            return fail(400, "姓名不能为空");
        }
        body.setId(id);
        fillDefaults(body);
        body.setInitial(normalizeInitial(body.getInitial(), body.getName()));

        int rows = employeeMapper.update(body);
        System.out.println("更新行数: " + rows + " name=" + body.getName()
                + " phone=" + body.getPhone() + " email=" + body.getEmail());
        if (rows == 0) {
            return fail(404, "id=" + id + " 不存在");
        }
        Employee saved = employeeMapper.selectById(id);
        return ok(toMap(saved == null ? body : saved));
    }

    @DeleteMapping("/emp/{id}")
    public Map<String, Object> delete(@PathVariable("id") int id) {
        System.out.println("========== 收到 DELETE /api/emp/" + id + " ==========");
        int rows = employeeMapper.deleteById(id);
        System.out.println("删除行数: " + rows);
        if (rows == 0) {
            return fail(404, "id=" + id + " 不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        return ok(data);
    }

    // ================= 内部工具 =================

    private Map<String, Object> ok(Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    private Map<String, Object> fail(int code, String message) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", code);
        result.put("message", message);
        result.put("data", new ArrayList<>());
        return result;
    }

    /** 键顺序固定：客户端详情页按这 10 个键渲染，不依赖服务端字段顺序 */
    private Map<String, Object> toMap(Employee e) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", e.getId());
        row.put("name", trimToEmpty(e.getName()));
        row.put("initial", trimToEmpty(e.getInitial()));
        row.put("empNo", trimToEmpty(e.getEmpNo()));
        row.put("dept", trimToEmpty(e.getDept()));
        row.put("title", trimToEmpty(e.getTitle()));
        row.put("phone", trimToEmpty(e.getPhone()));
        row.put("email", trimToEmpty(e.getEmail()));
        row.put("hireDate", trimToEmpty(e.getHireDate()));
        row.put("avatarUrl", trimToEmpty(e.getAvatarUrl()));
        return row;
    }

    private void fillDefaults(Employee e) {
        e.setEmpNo(trimToEmpty(e.getEmpNo()));
        e.setDept(trimToEmpty(e.getDept()));
        e.setTitle(trimToEmpty(e.getTitle()));
        e.setPhone(trimToEmpty(e.getPhone()));
        e.setEmail(trimToEmpty(e.getEmail()));
        e.setHireDate(trimToEmpty(e.getHireDate()));
        e.setAvatarUrl(trimToEmpty(e.getAvatarUrl()));
    }

    /**
     * 分组字母归一：只接受单个 A-Z（自动大写）或 #；否则按姓名首字符推：
     * 拉丁字母取大写，其余（中文/数字/符号）一律 #。
     * 中文 → 拼音首字母由客户端 InitialUtil 负责，服务端只做兜底，保证永远有合法值。
     */
    private String normalizeInitial(String initial, String name) {
        String v = trimToEmpty(initial);
        if (v.length() == 1) {
            char c = Character.toUpperCase(v.charAt(0));
            if ((c >= 'A' && c <= 'Z') || c == '#') {
                return String.valueOf(c);
            }
        }
        String n = trimToEmpty(name);
        if (!n.isEmpty()) {
            char c = Character.toUpperCase(n.charAt(0));
            if (c >= 'A' && c <= 'Z') {
                return String.valueOf(c);
            }
        }
        return "#";
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
