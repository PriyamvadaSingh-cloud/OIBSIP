
package com.library.digital.controller;

import com.library.digital.entity.LibraryUser;
import com.library.digital.repository.LibraryUserRepository;
import com.library.digital.service.IssueService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user/issues")
public class IssueController {

    private final IssueService issueService;
    private final LibraryUserRepository userRepository;

    public IssueController(
            IssueService issueService,
            LibraryUserRepository userRepository) {
        this.issueService = issueService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myIssues(
            @AuthenticationPrincipal UserDetails principal,
            Model model) {

        LibraryUser user = getLoggedInUser(principal);

        model.addAttribute("issues",
                issueService.getUserIssues(user.getId()));

        model.addAttribute("activeIssues",
                issueService.getActiveIssues(user.getId()));

        return "user/issues";
    }

    @PostMapping("/issue")
    public String issueBook(
            @RequestParam Long bookId,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirectAttributes) {

        try {
            LibraryUser user = getLoggedInUser(principal);

            issueService.issueBook(user.getId(), bookId);

            redirectAttributes.addFlashAttribute(
                    "success", "Book issued successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/user/issues";
    }

    @PostMapping("/{issueId}/return")
    public String returnBook(
            @PathVariable Long issueId,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirectAttributes) {

        try {
            LibraryUser user = getLoggedInUser(principal);

            issueService.returnBook(issueId, user.getId());

            redirectAttributes.addFlashAttribute(
                    "success", "Book returned successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/user/issues";
    }

    private LibraryUser getLoggedInUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));
    }
}
