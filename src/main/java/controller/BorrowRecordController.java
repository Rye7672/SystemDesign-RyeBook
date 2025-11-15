package com.example.quickbite.controller;

import com.example.quickbite.entity.BorrowRecord;
import com.example.quickbite.entity.BorrowItem;
import com.example.quickbite.entity.Book;
import com.example.quickbite.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow-records")
@CrossOrigin(origins = "*")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @PostMapping
    public Map<String, Object> createBorrowRecord(@RequestBody Map<String, Object> borrowData) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.valueOf(borrowData.get("userId").toString());
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) borrowData.get("items");
            String address = (String) borrowData.get("address");
            String phone = (String) borrowData.get("phone");

            // 转换借阅项数据
            List<BorrowItem> borrowItems = new ArrayList<>();
            for (Map<String, Object> itemData : itemsData) {
                BorrowItem borrowItem = new BorrowItem();

                // 创建Book对象并设置ID
                Book book = new Book();
                Map<String, Object> bookData = (Map<String, Object>) itemData.get("book");
                book.setId(Long.valueOf(bookData.get("id").toString()));
                borrowItem.setBook(book);

                // 设置数量
                borrowItem.setQuantity(Integer.valueOf(itemData.get("quantity").toString()));

                borrowItems.add(borrowItem);
            }

            BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(userId, borrowItems, address, phone);
            result.put("success", true);
            result.put("borrowRecord", borrowRecord);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    public List<BorrowRecord> getUserBorrowRecords(@PathVariable Long userId) {
        return borrowRecordService.getUserBorrowRecords(userId);
    }

    @GetMapping
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordService.getAllBorrowRecords();
    }

    @PutMapping("/{borrowRecordId}/status")
    public BorrowRecord updateBorrowRecordStatus(@PathVariable Long borrowRecordId, @RequestBody Map<String, String> statusData) {
        BorrowRecord.BorrowStatus status = BorrowRecord.BorrowStatus.valueOf(statusData.get("status"));
        return borrowRecordService.updateBorrowRecordStatus(borrowRecordId, status);
    }
}