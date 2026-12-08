package com.library.digital.repository;

import com.library.digital.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByRequestedAtDesc(Long userId);

    List<Reservation> findByStatusOrderByRequestedAtAsc(String status);

    Optional<Reservation> findByIdAndUserId(Long id, Long userId);
}