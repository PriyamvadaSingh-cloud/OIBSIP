
package com.library.digital.repository;

import com.library.digital.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDateTime;
import java.util.List;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    @EntityGraph(attributePaths = {"book"})
    List<IssueRecord> findByUserIdOrderByIssuedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"book"})
    List<IssueRecord> findByUserIdAndReturnedAtIsNull(Long userId);

    List<IssueRecord> findByReturnedAtIsNullAndDueAtBefore(LocalDateTime dateTime);

    boolean existsByUserIdAndBookIdAndReturnedAtIsNull(Long userId, Long bookId);
}
