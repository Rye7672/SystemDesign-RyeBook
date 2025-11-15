package com.example.quickbite.controller.admin;

import com.example.quickbite.entity.Book;
import com.example.quickbite.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/books")
@CrossOrigin(origins = "*")
public class AdminBookController {

    @Autowired
    private BookService bookService;

    // 管理员：获取所有图书
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    // 管理员：根据ID获取图书详情
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    // 管理员：添加新图书
    @PostMapping
    public Book addBook(@RequestBody Book book) {
        if (book.getStatus() == null) {
            book.setStatus(Book.Status.AVAILABLE);
        }
        return bookService.saveBook(book);
    }

    // 管理员：更新图书信息
    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book bookDetails) {
        Book existingBook = bookService.getBookById(id);
        if (existingBook == null) {
            throw new RuntimeException("图书不存在: " + id);
        }

        existingBook.setName(bookDetails.getName());
        existingBook.setDescription(bookDetails.getDescription());
        existingBook.setIsbn(bookDetails.getIsbn());
        existingBook.setAuthor(bookDetails.getAuthor());
        existingBook.setPublisher(bookDetails.getPublisher());
        existingBook.setPublicationYear(bookDetails.getPublicationYear());
        existingBook.setImage(bookDetails.getImage());

        if (bookDetails.getStatus() != null) {
            existingBook.setStatus(bookDetails.getStatus());
        }
        return bookService.saveBook(existingBook);
    }

    // 管理员：删除图书
    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }
}