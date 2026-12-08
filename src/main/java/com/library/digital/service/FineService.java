
package com.library.digital.service;

import com.library.digital.entity.Fine;
import com.library.digital.repository.FineRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    private final FineRepository fineRepository;

    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Fine> getUnpaidFines() {
        return fineRepository.findByStatus("UNPAID");
    }

    @Transactional(readOnly = true)
    public List<Fine> getUserFines(Long userId) {
        return fineRepository.findByIssueRecordUserId(userId);
    }

    @Transactional
    public Fine markFineAsPaid(Long fineId) {

        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Fine not found."));

        if (!"UNPAID".equals(fine.getStatus())) {
            throw new IllegalArgumentException(
                    "Only unpaid fines can be marked as paid.");
        }

        fine.setStatus("PAID");
        fine.setPaidAt(LocalDateTime.now());

        return fineRepository.save(fine);
    }

    @Transactional
    public Fine waiveFine(Long fineId) {

        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Fine not found."));

        if (!"UNPAID".equals(fine.getStatus())) {
            throw new IllegalArgumentException(
                    "Only unpaid fines can be waived.");
        }

        fine.setStatus("WAIVED");

        return fineRepository.save(fine);
    }
}
