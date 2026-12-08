
package com.library.digital.service;

import com.library.digital.entity.Book;
import com.library.digital.repository.BookRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllActiveBooks() {
        return bookRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Page<Book> getActiveBooks(Pageable pageable) {
        return bookRepository.findByActiveTrue(pageable);
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .filter(Book::isActive)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found."));
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryIdAndActiveTrue(categoryId);
    }

    @Transactional
    public Book addBook(Book book) {
        if (book.getIsbn() != null && !book.getIsbn().isBlank()
                && bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("ISBN already exists.");
        }

        if (book.getTotalCopies() == null || book.getTotalCopies() < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }

        book.setAvailableCopies(book.getTotalCopies());
        book.setActive(true);

        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(Long id, Book updatedBook) {
        Book existing = getBookById(id);

        if (updatedBook.getIsbn() != null && !updatedBook.getIsbn().isBlank()) {
            bookRepository.findByIsbn(updatedBook.getIsbn())
                    .filter(book -> !book.getId().equals(id))
                    .ifPresent(book -> {
                        throw new IllegalArgumentException("ISBN already exists.");
                    });
        }

        if (updatedBook.getTotalCopies() == null
                || updatedBook.getTotalCopies() < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }

        int issuedCopies = existing.getTotalCopies() - existing.getAvailableCopies();

        if (updatedBook.getTotalCopies() < issuedCopies) {
            throw new IllegalArgumentException(
                    "Total copies cannot be less than currently issued copies.");
        }

        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setIsbn(updatedBook.getIsbn());
        existing.setDescription(updatedBook.getDescription());
        existing.setPublisher(updatedBook.getPublisher());
        existing.setPublicationYear(updatedBook.getPublicationYear());
        existing.setCategory(updatedBook.getCategory());
        existing.setTotalCopies(updatedBook.getTotalCopies());
        existing.setAvailableCopies(updatedBook.getTotalCopies() - issuedCopies);

        return bookRepository.save(existing);
    }

    @Transactional
    public void deactivateBook(Long id) {
        Book book = getBookById(id);
        book.setActive(false);
        bookRepository.save(book);
    }
}
