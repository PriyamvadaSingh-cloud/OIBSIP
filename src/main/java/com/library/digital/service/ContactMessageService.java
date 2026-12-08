
package com.library.digital.service;

import com.library.digital.entity.ContactMessage;
import com.library.digital.entity.LibraryUser;
import com.library.digital.repository.ContactMessageRepository;
import com.library.digital.repository.LibraryUserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactMessageService {

    private final ContactMessageRepository contactRepository;
    private final LibraryUserRepository userRepository;

    public ContactMessageService(
            ContactMessageRepository contactRepository,
            LibraryUserRepository userRepository) {

        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ContactMessage submitMessage(
            String senderName,
            String senderEmail,
            String subject,
            String message,
            Long userId) {

        ContactMessage contact = new ContactMessage();

        contact.setSenderName(senderName);
        contact.setSenderEmail(senderEmail);
        contact.setSubject(subject);
        contact.setMessage(message);
        contact.setStatus("NEW");

        if (userId != null) {
            LibraryUser user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found."));

            contact.setUser(user);
        }

        return contactRepository.save(contact);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> getMessagesByStatus(String status) {
        return contactRepository.findByStatusOrderBySubmittedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> getAllMessages() {
        return contactRepository.findAll();
    }

    @Transactional
    public ContactMessage updateMessageStatus(
            Long messageId,
            String status) {

        if (!List.of("NEW", "IN_PROGRESS", "RESOLVED").contains(status)) {
            throw new IllegalArgumentException("Invalid message status.");
        }

        ContactMessage contact = contactRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message not found."));

        contact.setStatus(status);

        if ("RESOLVED".equals(status)) {
            contact.setResolvedAt(LocalDateTime.now());
        } else {
            contact.setResolvedAt(null);
        }

        return contactRepository.save(contact);
    }
}
