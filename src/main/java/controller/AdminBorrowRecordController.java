package com.example.quickbite.controller.admin;

import com.example.quickbite.entity.BorrowRecord;
import com.example.quickbite.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/borrow-records")
@CrossOrigin(origins = "*")
public class AdminBorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    // 管理员：获取所有借阅记录
    @GetMapping
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordService.getAllBorrowRecords();
    }

    // 管理员：根据ID获取借阅记录详情
    @GetMapping("/{borrowRecordId}")
    public BorrowRecord getBorrowRecordById(@PathVariable Long borrowRecordId) {
        return borrowRecordService.getBorrowRecordById(borrowRecordId);
    }

    // 管理员：更新借阅记录状态
    @PutMapping("/{borrowRecordId}/status")
    public BorrowRecord updateBorrowRecordStatus(@PathVariable Long borrowRecordId, @RequestBody BorrowRecord.BorrowStatus newStatus) {
        return borrowRecordService.updateBorrowRecordStatus(borrowRecordId, newStatus);
    }
}