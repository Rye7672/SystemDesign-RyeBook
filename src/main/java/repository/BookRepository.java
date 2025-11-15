package com.example.quickbite.repository;

import com.example.quickbite.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByStatus(Book.Status status);
    List<Book> findByNameContainingIgnoreCase(String name);  // 新增：按书名搜索
    List<Book> findByAuthorContainingIgnoreCase(String author);  // 新增：按作者搜索
}