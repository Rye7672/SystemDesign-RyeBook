package com.example.quickbite.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "borrow_record")  // 表名改为borrow_record
public class BorrowRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String borrowNumber;  // 借阅编号

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private BorrowStatus status = BorrowStatus.PENDING;  // 借阅状态

    private String address;  // 取书地址
    private String phone;    // 联系电话

    private LocalDateTime borrowTime = LocalDateTime.now();  // 借阅时间
    private LocalDateTime dueTime;  // 应还时间
    private LocalDateTime returnTime;  // 实际归还时间
    private LocalDateTime updateTime = LocalDateTime.now();

    @OneToMany(mappedBy = "borrowRecord", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BorrowItem> items = new ArrayList<>();

    public enum BorrowStatus {
        PENDING,      // 待处理
        APPROVED,     // 已批准
        BORROWED,     // 已借出
        OVERDUE,      // 已逾期
        RETURNED,     // 已归还
        CANCELLED     // 已取消
    }
}