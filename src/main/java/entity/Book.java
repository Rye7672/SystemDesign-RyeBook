package com.example.quickbite.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Data
@Table(name = "book")  // 表名改为book
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;  // 书名

    private String description;  // 图书描述

    @Column(nullable = false)
    private String isbn;  // ISBN号，替代原来的price

    private String author;  // 作者
    private String publisher;  // 出版社
    private Integer publicationYear;  // 出版年份

    private String image;  // 图书封面

    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;  // 借阅状态

    public enum Status {
        AVAILABLE,    // 可借阅
        BORROWED,     // 已借出
        UNAVAILABLE   // 不可借阅
    }
}