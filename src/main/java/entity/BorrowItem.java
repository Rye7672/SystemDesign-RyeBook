package com.example.quickbite.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "borrow_item")  // 表名改为borrow_item
public class BorrowItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "borrow_record_id", nullable = false)
    private BorrowRecord borrowRecord;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private Integer quantity = 1;  // 借阅数量，通常为1

    private LocalDateTime dueTime;  // 应还时间

    // 计算应还时间（借阅后30天）
    public void calculateDueTime() {
        this.dueTime = LocalDateTime.now().plusDays(30);
    }
}