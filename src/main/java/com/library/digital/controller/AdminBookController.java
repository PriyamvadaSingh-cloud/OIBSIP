
package com.library.digital.controller;

import com.library.digital.dto.BookRequest;
import com.library.digital.entity.Book;
import com.library.digital.service.BookService;
import com.library.digital.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public AdminBookController(
            BookService bookService,
            CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllActiveBooks());
        return "admin/books/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("bookRequest", new BookRequest());
        model.addAttribute("categories", categoryService.getAllActiveCategories());
        model.addAttribute("pageTitle", "Add New Book");

        return "admin/books/form";
    }

    @PostMapping
    public String addBook(
            @Valid @ModelAttribute("bookRequest") BookRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllActiveCategories());
            model.addAttribute("pageTitle", "Add New Book");
            return "admin/books/form";
        }

        Book book = new Book();
        copyRequestToBook(request, book);

        bookService.addBook(book);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Book added successfully!");

        return "redirect:/admin/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        Book book = bookService.getBookById(id);

        BookRequest request = new BookRequest();
        request.setTitle(book.getTitle());
        request.setAuthor(book.getAuthor());
        request.setIsbn(book.getIsbn());
        request.setDescription(book.getDescription());
        request.setPublisher(book.getPublisher());
        request.setPublicationYear(book.getPublicationYear());
        request.setCategoryId(book.getCategory().getId());
        request.setTotalCopies(book.getTotalCopies());

        model.addAttribute("bookRequest", request);
        model.addAttribute("categories", categoryService.getAllActiveCategories());
        model.addAttribute("pageTitle", "Edit Book");
        model.addAttribute("bookId", id);

        return "admin/books/form";
    }

    @PostMapping("/edit/{id}")
    public String updateBook(
            @PathVariable Long id,
            @Valid @ModelAttribute("bookRequest") BookRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllActiveCategories());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("bookId", id);
            return "admin/books/form";
        }

        Book book = new Book();
        copyRequestToBook(request, book);

        bookService.updateBook(id, book);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Book updated successfully!");

        return "redirect:/admin/books";
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateBook(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        bookService.deactivateBook(id);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Book deactivated successfully!");

        return "redirect:/admin/books";
    }

    private void copyRequestToBook(BookRequest request, Book book) {

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setDescription(request.getDescription());
        book.setPublisher(request.getPublisher());
        book.setPublicationYear(request.getPublicationYear());
        book.setTotalCopies(request.getTotalCopies());

        book.setCategory(
                categoryService.getCategoryById(request.getCategoryId())
        );
    }
}
