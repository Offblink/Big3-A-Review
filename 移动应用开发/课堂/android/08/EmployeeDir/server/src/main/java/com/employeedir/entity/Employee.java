package com.employeedir.entity;

/**
 * 员工实体：与 H2 里的 employee 表一一对应。
 * 列名是 snake_case（emp_no / hire_date / avatar_url），MyBatis 开了
 * mapUnderscoreToCamelCase，查询结果自动映射到这里的驼峰属性。
 */
public class Employee {
    private Integer id;
    /** 姓名，例：张三 */
    private String name;
    /** 分组字母（A-Z 或 #），由姓名首字派生，列表页按它分组 */
    private String initial;
    /** 工号，例：E1001 */
    private String empNo;
    /** 部门，例：研发部 */
    private String dept;
    /** 职位，例：Android 工程师 */
    private String title;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 入职日期，yyyy-MM-dd（字符串，课程口径不做 Date 类型） */
    private String hireDate;
    /** 头像相对路径，例：avatars/zhangsan.png；空串 = 客户端用占位图 */
    private String avatarUrl;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInitial() { return initial; }
    public void setInitial(String initial) { this.initial = initial; }

    public String getEmpNo() { return empNo; }
    public void setEmpNo(String empNo) { this.empNo = empNo; }

    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHireDate() { return hireDate; }
    public void setHireDate(String hireDate) { this.hireDate = hireDate; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
