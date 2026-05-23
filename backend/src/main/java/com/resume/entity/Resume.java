package com.resume.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "resume", autoResultMap = true)
public class Resume {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    private String email;

    private String school;

    private String major;

    private String degree;

    private String graduationYear;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> skills;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Project> projects;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Internship> internships;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> awards;

    private String targetPosition;

    private String jobDescription;

    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @Data
    public static class Project {
        private String name;
        private String role;
        private String techStack;
        private String description;
        private String result;
    }

    @Data
    public static class Internship {
        private String company;
        private String position;
        private String period;
        private String description;
    }
}
