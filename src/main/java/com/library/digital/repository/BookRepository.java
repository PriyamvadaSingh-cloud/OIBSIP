
package com.library.digital.repository;

import com.library.digital.entity.Book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Modifying
    @Query("""
        UPDATE Book b
        SET b.availableCopies = b.availableCopies - 1
        WHERE b.id = :bookId
          AND b.active = true
          AND b.availableCopies > 0
    """)
    int decreaseAvailableCopies(@Param("bookId") Long bookId);

    @Modifying
    @Query("""
        UPDATE Book b
        SET b.availableCopies = b.availableCopies + 1
        WHERE b.id = :bookId
          AND b.availableCopies < b.totalCopies
    """)
    int increaseAvailableCopies(@Param("bookId") Long bookId);

    @EntityGraph(attributePaths = {"category"})
    List<Book> findByActiveTrue();

    @EntityGraph(attributePaths = {"category"})
    Page<Book> findByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    List<Book> findByCategoryIdAndActiveTrue(Long categoryId);

    Optional<Book> findByIsbn(String isbn);
}
