
package com.library.digital.controller;

import com.library.digital.service.BookService;
import com.library.digital.service.CategoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookController(
            BookService bookService,
            CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping("/books")
    public String books(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        Page<?> books = bookService.getActiveBooks(
                PageRequest.of(safePage, safeSize)
        );

        model.addAttribute("books", books);
      model.addAttribute("categories", categoryService.getAllActiveCategories());

        return "books/list";
    }
}
