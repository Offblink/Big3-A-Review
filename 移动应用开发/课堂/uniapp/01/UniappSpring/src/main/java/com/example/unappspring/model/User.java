package com.example.unappspring.model;

/**
 * 用户模型：表格的每一行就是一个 User。
 * 不连数据库，数据由 Controller 在内存里模拟。
 */
public class User {
    private Integer id;
    private String name;
    private Integer age;
    private String gender;
    private String city;
    private String phone;

    public User() {
    }

    public User(Integer id, String name, Integer age, String gender, String city, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.city = city;
        this.phone = phone;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
