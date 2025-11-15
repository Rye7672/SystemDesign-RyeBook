package com.example.quickbite.service;

import com.example.quickbite.entity.*;
import com.example.quickbite.repository.BookRepository;
import com.example.quickbite.repository.BorrowRecordRepository;
import com.example.quickbite.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BorrowRecordService {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    // 管理员端：根据ID获取借阅记录
    public BorrowRecord getBorrowRecordById(Long borrowRecordId) {
        return borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new RuntimeException("借阅记录不存在: " + borrowRecordId));
    }

    @Transactional
    public BorrowRecord createBorrowRecord(Long userId, List<BorrowItem> itemRequests, String address, String phone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setBorrowNumber("BR" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        borrowRecord.setUser(user);
        borrowRecord.setStatus(BorrowRecord.BorrowStatus.PENDING);
        borrowRecord.setAddress(address);
        borrowRecord.setPhone(phone);

        for (BorrowItem itemRequest : itemRequests) {
            // 从数据库获取完整的Book对象
            Book book = bookRepository.findById(itemRequest.getBook().getId())
                    .orElseThrow(() -> new RuntimeException("图书不存在: " + itemRequest.getBook().getId()));

            if (book.getStatus() != Book.Status.AVAILABLE) {
                throw new RuntimeException("图书 " + book.getName() + " 已被借出");
            }

            BorrowItem borrowItem = new BorrowItem();
            borrowItem.setBorrowRecord(borrowRecord);
            borrowItem.setBook(book);
            borrowItem.setQuantity(itemRequest.getQuantity());
            borrowItem.calculateDueTime();  // 计算应还时间

            // 更新图书状态为已借出
            book.setStatus(Book.Status.BORROWED);

            borrowRecord.getItems().add(borrowItem);
        }

        return borrowRecordRepository.save(borrowRecord);
    }

    public List<BorrowRecord> getUserBorrowRecords(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return borrowRecordRepository.findByUserOrderByBorrowTimeDesc(user);
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordRepository.findAllByOrderByBorrowTimeDesc();
    }

    public BorrowRecord updateBorrowRecordStatus(Long borrowRecordId, BorrowRecord.BorrowStatus status) {
        BorrowRecord borrowRecord = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new RuntimeException("借阅记录不存在"));
        borrowRecord.setStatus(status);
        borrowRecord.setUpdateTime(LocalDateTime.now());

        // 如果是归还状态，更新图书状态
        if (status == BorrowRecord.BorrowStatus.RETURNED) {
            for (BorrowItem item : borrowRecord.getItems()) {
                Book book = item.getBook();
                book.setStatus(Book.Status.AVAILABLE);
                bookRepository.save(book);
            }
            borrowRecord.setReturnTime(LocalDateTime.now());
        }

        return borrowRecordRepository.save(borrowRecord);
    }
}