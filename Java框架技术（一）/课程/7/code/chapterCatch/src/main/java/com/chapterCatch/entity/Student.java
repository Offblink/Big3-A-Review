package com.chapterCatch.entity;

import java.io.Serializable;

/**
 * MyBatis 缓存演示用的学生实体
 *
 * ⚠️ 二级缓存要求：实体类必须实现 Serializable 接口
 *   因为二级缓存是跨 SqlSession 的，数据可能需要序列化存储
 *   （如使用 EhCache / Redis 等第三方缓存时）
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private Integer age;
    private String email;
    private String major;
    private Double score;

    public Student() {
    }

    public Student(String name, Integer age, String email, String major, Double score) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.major = major;
        this.score = score;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                ", major='" + major + '\'' +
                ", score=" + score +
                '}';
    }
}