package com.and01.chapter02;

import java.io.Serializable;

/**
 * 第二章案例：学生信息实体类
 *
 * 功能说明：
 * 1. 实现Serializable接口，用于Activity间传递复杂对象
 * 2. 包含学生基本信息字段
 * 3. 提供完整的getter/setter方法
 *
 * 使用方式（发送方）：
 *   Student student = new Student("001", "张三", 20, "软件1班", 95.5);
 *   intent.putExtra("student", student);
 *
 * 使用方式（接收方）：
 *   Student student = (Student) getIntent().getSerializableExtra("student");
 *
 * 知识点：
 * - Serializable接口实现
 * - 对象序列化
 * - Intent传递复杂对象
 */
public class Student implements Serializable {

    // 学号
    private String studentId;
    // 姓名
    private String name;
    // 年龄
    private int age;
    // 班级
    private String className;
    // 成绩
    private double score;

    /**
     * 全参构造方法
     */
    public Student(String studentId, String name, int age, String className, double score) {
        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.className = className;
        this.score = score;
    }

    // === Getter and Setter ===

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", className='" + className + '\'' +
                ", score=" + score +
                '}';
    }
}
