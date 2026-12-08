
package com.library.digital.service;

import com.library.digital.entity.Book;
import com.library.digital.entity.IssueRecord;
import com.library.digital.entity.LibraryUser;
import com.library.digital.entity.Reservation;
import com.library.digital.repository.BookRepository;
import com.library.digital.repository.IssueRecordRepository;
import com.library.digital.repository.LibraryUserRepository;
import com.library.digital.repository.ReservationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final LibraryUserRepository userRepository;
    private final IssueRecordRepository issueRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            LibraryUserRepository userRepository,
            IssueRecordRepository issueRepository) {

        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.issueRepository = issueRepository;
    }

    @Transactional
    public Reservation createReservation(Long userId, Long bookId) {

        LibraryUser user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        Book book = bookRepository.findById(bookId)
                .filter(Book::isActive)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found."));

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("User account is disabled.");
        }

        if (book.getAvailableCopies() > 0) {
            throw new IllegalArgumentException(
                    "Book is available. Please issue it directly.");
        }

        boolean alreadyReserved = reservationRepository
                .findByUserIdOrderByRequestedAtDesc(userId)
                .stream()
                .anyMatch(r -> r.getBook().getId().equals(bookId)
                        && List.of("PENDING", "APPROVED", "READY_FOR_PICKUP")
                                .contains(r.getStatus()));

        if (alreadyReserved) {
            throw new IllegalArgumentException(
                    "You already have an active reservation for this book.");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus("PENDING");

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation approveReservation(Long reservationId) {

        Reservation reservation = getReservation(reservationId);

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending reservations can be approved.");
        }

        reservation.setStatus("APPROVED");

        if (reservation.getBook().getAvailableCopies() > 0) {
            markReady(reservation);
        }

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation markReadyForPickup(Long reservationId) {

        Reservation reservation = getReservation(reservationId);

        if (!"APPROVED".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only approved reservations can be marked ready.");
        }

        if (reservation.getBook().getAvailableCopies() <= 0) {
            throw new IllegalArgumentException(
                    "No copies are currently available.");
        }

        markReady(reservation);

        return reservationRepository.save(reservation);
    }

    private void markReady(Reservation reservation) {
        reservation.setStatus("READY_FOR_PICKUP");
        reservation.setExpiresAt(LocalDateTime.now().plusHours(48));
    }

    @Transactional
    public IssueRecord fulfillReservation(Long reservationId, Long userId) {

        Reservation reservation = reservationRepository
                .findByIdAndUserId(reservationId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found."));

        if (!"READY_FOR_PICKUP".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Reservation is not ready for pickup.");
        }

        if (reservation.getExpiresAt() == null
                || LocalDateTime.now().isAfter(reservation.getExpiresAt())) {
            reservation.setStatus("EXPIRED");
            reservationRepository.save(reservation);
            throw new IllegalArgumentException("Reservation has expired.");
        }

        if (issueRepository.existsByUserIdAndBookIdAndReturnedAtIsNull(
                userId, reservation.getBook().getId())) {
            throw new IllegalArgumentException(
                    "You already have this book issued.");
        }

        int updated = bookRepository.decreaseAvailableCopies(
                reservation.getBook().getId());

        if (updated == 0) {
            throw new IllegalArgumentException(
                    "No copies are currently available.");
        }

        IssueRecord record = new IssueRecord();
        record.setUser(reservation.getUser());
        record.setBook(reservation.getBook());
        record.setDueAt(LocalDateTime.now().plusDays(14));

        IssueRecord savedRecord = issueRepository.save(record);

        reservation.setStatus("FULFILLED");
        reservation.setFulfilledAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        return savedRecord;
    }

    @Transactional
    public Reservation rejectReservation(Long reservationId) {

        Reservation reservation = getReservation(reservationId);

        if (!List.of("PENDING", "APPROVED").contains(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "This reservation cannot be rejected.");
        }

        reservation.setStatus("REJECTED");

        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository
                .findByUserIdOrderByRequestedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByStatus(String status) {
        return reservationRepository
                .findByStatusOrderByRequestedAtAsc(status);
    }

    private Reservation getReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found."));
    }
}
