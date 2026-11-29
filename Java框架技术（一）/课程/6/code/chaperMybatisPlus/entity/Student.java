package com.chaperMybatisPlus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Student 实体类
 *
 * MyBatis-Plus 核心注解演示：
 *   @TableName      — 指定表名（类名与表名不一致时使用）
 *   @TableId        — 指定主键字段 & 主键策略
 *   @TableField     — 指定字段映射 / 自动填充 / 是否存在于表中
 *   @TableLogic     — 逻辑删除（删除时实际执行 UPDATE，查询时自动加 WHERE）
 *   @Version        — 乐观锁（更新时自动校验并递增版本号）
 *
 * 字段设计覆盖 MP 常见场景：
 *   id          主键，自增
 *   name/age/email/major  普通字段
 *   score       分数（演示 TableField 的 insertStrategy/updateStrategy）
 *   version     乐观锁版本号
 *   deleted     逻辑删除标记
 *   create_time 创建时间（自动填充 INSERT）
 *   update_time 更新时间（自动填充 INSERT & UPDATE）
 */
@TableName("mp_student")  //指定表名 标准的映射关系
@Data //自动添加getter和setter方法
@AllArgsConstructor
@NoArgsConstructor
public class Student implements Serializable { //创建一个模型类

    private static final long serialVersionUID = 1L;

    /**
     * 主键 —— 数据库自增
     * IdType.AUTO：数据库自增（最常用）
     * 其他策略：ASSIGN_ID(雪花算法)、ASSIGN_UUID、INPUT(手动赋值) 等
     */
    @TableId( value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 姓名 —— 普通字段
     * 表字段名默认为 name（驼峰转下划线），若不一致可用 value 属性指定
     */
    @TableField("name")
    private String name;

    private Integer age;

    private String email;

    private String major;

    /**
     * 分数 —— 演示 updateStrategy = NOT_NULL
     * 当 score 为 null 时，UPDATE 语句不会包含该字段（避免把原值覆盖为 null）
     */
    @TableField(updateStrategy = FieldStrategy.NOT_NULL) //字段取值上的约束，当值为null时，不更新该字段
    private Double score;

    /**
     * 乐观锁版本号
     * 更新时 MP 自动追加 WHERE version = 旧值，并 SET version = 旧值+1
     * 配合 MybatisPlusConfig 中的 OptimisticLockerInnerInterceptor 插件生效
     */
    @Version
    private Integer version;

    /**
     * 逻辑删除标记
     * 0 = 未删除，1 = 已删除
     * 删除时执行 UPDATE SET deleted = 1，查询时自动追加 WHERE deleted = 0
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间 —— 自动填充（INSERT 时填充）
     * 填充逻辑在 MyMetaObjectHandler 中实现
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间 —— 自动填充（INSERT 和 UPDATE 时都填充）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;



    public Student(String name, Integer age, String email, String major, Double score) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.major = major;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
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
                ", version=" + version +
                ", deleted=" + deleted +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}