package com.example.quickbite.repository;

import com.example.quickbite.entity.Book;
import com.example.quickbite.entity.BorrowRecord;
import com.example.quickbite.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserOrderByBorrowTimeDesc(User user);
    List<BorrowRecord> findAllByOrderByBorrowTimeDesc();
    List<BorrowRecord> findByStatus(BorrowRecord.BorrowStatus status);  // 新增：按状态查询
}