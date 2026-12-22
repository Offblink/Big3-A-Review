package com.employeedir.data;

/**
 * 员工模型：字段名与后端 JSON 键一一对应（Gson 直接反射）。
 * 后端固定键序：id / name / initial / empNo / dept / title / phone / email / hireDate / avatarUrl
 */
public class Employee {
    private int id;
    private String name;
    private String initial;
    private String empNo;
    private String dept;
    private String title;
    private String phone;
    private String email;
    private String hireDate;
    private String avatarUrl;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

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
