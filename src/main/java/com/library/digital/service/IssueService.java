
package com.library.digital.service;

import com.library.digital.entity.Book;
import com.library.digital.entity.Fine;
import com.library.digital.entity.IssueRecord;
import com.library.digital.entity.LibraryUser;
import com.library.digital.repository.BookRepository;
import com.library.digital.repository.FineRepository;
import com.library.digital.repository.IssueRecordRepository;
import com.library.digital.repository.LibraryUserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class IssueService {

    private static final int LOAN_PERIOD_DAYS = 14;
    private static final BigDecimal DAILY_FINE = new BigDecimal("5.00");

    private final BookRepository bookRepository;
    private final IssueRecordRepository issueRepository;
    private final LibraryUserRepository userRepository;
    private final FineRepository fineRepository;

    public IssueService(
            BookRepository bookRepository,
            IssueRecordRepository issueRepository,
            LibraryUserRepository userRepository,
            FineRepository fineRepository) {

        this.bookRepository = bookRepository;
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
    }

    @Transactional
    public IssueRecord issueBook(Long userId, Long bookId) {

        LibraryUser user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("User account is disabled.");
        }

        Book book = bookRepository.findById(bookId)
                .filter(Book::isActive)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found."));

        if (issueRepository.existsByUserIdAndBookIdAndReturnedAtIsNull(
                userId, bookId)) {
            throw new IllegalArgumentException(
                    "You already have this book issued.");
        }

        int updated = bookRepository.decreaseAvailableCopies(bookId);

        if (updated == 0) {
            throw new IllegalArgumentException(
                    "No copies are currently available.");
        }

        IssueRecord record = new IssueRecord();
        record.setUser(user);
        record.setBook(book);
        record.setDueAt(LocalDateTime.now().plusDays(LOAN_PERIOD_DAYS));

        return issueRepository.save(record);
    }

    @Transactional
    public IssueRecord returnBook(Long issueId, Long userId) {

        IssueRecord record = issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Issue record not found."));

        if (!record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You cannot return another user's book.");
        }

        if (record.getReturnedAt() != null) {
            throw new IllegalArgumentException("Book already returned.");
        }

        LocalDateTime returnedAt = LocalDateTime.now();
        record.setReturnedAt(returnedAt);

        long overdueDays = 0;

        if (returnedAt.toLocalDate().isAfter(record.getDueAt().toLocalDate())) {
            overdueDays = ChronoUnit.DAYS.between(
                    record.getDueAt().toLocalDate(),
                    returnedAt.toLocalDate());
        }

        if (overdueDays > 0) {
            Fine fine = new Fine();
            fine.setIssueRecord(record);
            fine.setAmount(DAILY_FINE.multiply(BigDecimal.valueOf(overdueDays)));
            fine.setStatus("UNPAID");

            fineRepository.save(fine);
        }

        int updated = bookRepository.increaseAvailableCopies(
                record.getBook().getId());

        if (updated == 0) {
            throw new IllegalStateException(
                    "Could not update available book copies.");
        }

        return record;
    }

    @Transactional(readOnly = true)
    public List<IssueRecord> getUserIssues(Long userId) {
        return issueRepository.findByUserIdOrderByIssuedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<IssueRecord> getActiveIssues(Long userId) {
        return issueRepository.findByUserIdAndReturnedAtIsNull(userId);
    }

    @Transactional(readOnly = true)
    public List<IssueRecord> getOverdueIssues() {
        return issueRepository.findByReturnedAtIsNullAndDueAtBefore(
                LocalDateTime.now());
    }
}
