package com.library.digital.repository;

import com.library.digital.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByStatus(String status);

    List<Fine> findByIssueRecordUserId(Long userId);
}