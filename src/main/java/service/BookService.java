package com.example.quickbite.service;

import com.example.quickbite.entity.Book;
import com.example.quickbite.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    // 用户端：只获取可借阅的图书
    public List<Book> getAllAvailableBooks() {
        return bookRepository.findByStatus(Book.Status.AVAILABLE);
    }

    // 管理员端：获取所有图书
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在: " + id));
    }

    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    // 管理员端：删除图书
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("图书不存在: " + id);
        }
        bookRepository.deleteById(id);
    }

    // 搜索图书
    public List<Book> searchBooks(String keyword) {
        List<Book> byName = bookRepository.findByNameContainingIgnoreCase(keyword);
        List<Book> byAuthor = bookRepository.findByAuthorContainingIgnoreCase(keyword);

        // 合并结果并去重
        byName.addAll(byAuthor.stream()
                .filter(book -> !byName.contains(book))
                .toList());

        return byName;
    }
}