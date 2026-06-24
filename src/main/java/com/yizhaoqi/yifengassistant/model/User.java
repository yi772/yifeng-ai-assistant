package com.yizhaoqi.yifengassistant.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

//Java代码                        →       数据库
//        ┌─────────────────────────────┐        ┌─────────────────┐
//        │UserRepository extends       │        │ user表          │
//        │  JpaRepository<User, Long>  │  →     │ ┌─────────────┐ │
//        │                             │        │ │ id          │ │
//        │User类有@Entity注解           │        │ │ username    │ │
//        │  @Table(name = "user")      │  →     │ │ password    │ │
//        │  id字段有@Id注解             │        │ │ email       │ │
//        │  username字段有@Column注解   │  →     │ └─────────────┘ │
//        └─────────────────────────────┘        └─────────────────┘


@Data
@Entity   // 必须的！声明这是一个JPA实体类

// 可选的，用于指定表名和约束
@Table(name = "users",  // 表名
        uniqueConstraints = // 唯一约束
        @UniqueConstraint(columnNames = "username"))

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "org_tags")
    private String orgTags; // 用户所属组织标签，多个用逗号分隔

    @Column(name = "primary_org")
    private String primaryOrg; // 用户主组织标签

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum Role {
        USER, ADMIN
    }
}
