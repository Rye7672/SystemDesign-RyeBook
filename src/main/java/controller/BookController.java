package com.example.quickbite.controller;

import com.example.quickbite.entity.Book;
import com.example.quickbite.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    @Autowired
    private BookService bookService;

    // 获取所有可借阅图书
    @GetMapping
    public List<Book> getAvailableBooks() {
        return bookService.getAllAvailableBooks();
    }

    // 搜索图书
    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam String keyword) {
        return bookService.searchBooks(keyword);
    }

    // 根据ID获取图书详情
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @GetMapping("/test")
    public String test() {
        return "图书API工作正常！";
    }
}