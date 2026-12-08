
package com.library.digital.controller;

import com.library.digital.dto.ContactMessageRequest;
import com.library.digital.entity.LibraryUser;
import com.library.digital.repository.LibraryUserRepository;
import com.library.digital.service.ContactMessageService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final ContactMessageService contactService;
    private final LibraryUserRepository userRepository;

    public ContactController(
            ContactMessageService contactService,
            LibraryUserRepository userRepository) {
        this.contactService = contactService;
        this.userRepository = userRepository;
    }

    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("contactRequest", new ContactMessageRequest());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContactMessage(
            @Valid @ModelAttribute("contactRequest")
            ContactMessageRequest request,
            BindingResult result,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "contact";
        }

        try {
            Long userId = null;

            if (principal != null) {
                LibraryUser user = userRepository
                        .findByEmail(principal.getUsername())
                        .orElseThrow(() ->
                                new IllegalArgumentException("User account not found."));

                userId = user.getId();
            }

            contactService.submitMessage(
                    request.getSenderName(),
                    request.getSenderEmail(),
                    request.getSubject(),
                    request.getMessage(),
                    userId
            );

            redirectAttributes.addFlashAttribute(
                    "success", "Your message has been submitted successfully.");

            return "redirect:/contact";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "contact";
        }
    }

    @GetMapping("/admin/messages")
    public String allMessages(
            @RequestParam(required = false) String status,
            Model model) {

        if (status == null || status.isBlank()) {
            model.addAttribute("messages", contactService.getAllMessages());
        } else {
            model.addAttribute("messages",
                    contactService.getMessagesByStatus(status));
        }

        model.addAttribute("selectedStatus", status);

        return "admin/messages/list";
    }

    @PostMapping("/admin/messages/{messageId}/status")
    public String updateMessageStatus(
            @PathVariable Long messageId,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {
            contactService.updateMessageStatus(messageId, status);

            redirectAttributes.addFlashAttribute(
                    "success", "Message status updated successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/messages";
    }
}
