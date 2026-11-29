package com.chaperMybatisPlus.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * StudentAR —— Active Record 模式专用实体
 *
 * ── 与 Student 的区别 ──
 *   Student  implements Serializable     ← 纯 POJO，配合 Mapper 使用
 *   StudentAR extends Model<StudentAR>  ← 继承 Model，自身就是 DAO
 *
 * ── AR 模式两个必要条件 ──
 *   1. 实体 extends Model<T>          ← 让实体拥有 insert/select/update/delete 方法
 *   2. 对应 Mapper extends BaseMapper<T>  ← 底层还是走 Mapper（MP 通过反射自动绑定）
 */
@TableName("mp_student")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentAR extends Model<StudentAR> {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer age;

    private String email;

    private String major;

    @TableField(updateStrategy = FieldStrategy.NOT_NULL)
    private Double score;

    @Version
    private Integer version;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public StudentAR(String name, Integer age, String email, String major, Double score) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.major = major;
        this.score = score;
    }

    @Override
    public String toString() {
        return "StudentAR{" +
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