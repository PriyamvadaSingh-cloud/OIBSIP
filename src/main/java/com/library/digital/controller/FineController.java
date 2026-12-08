
package com.library.digital.controller;

import com.library.digital.entity.LibraryUser;
import com.library.digital.repository.LibraryUserRepository;
import com.library.digital.service.FineService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FineController {

    private final FineService fineService;
    private final LibraryUserRepository userRepository;

    public FineController(
            FineService fineService,
            LibraryUserRepository userRepository) {
        this.fineService = fineService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/fines")
    public String myFines(
            @AuthenticationPrincipal UserDetails principal,
            Model model) {

        LibraryUser user = getLoggedInUser(principal);

        model.addAttribute("fines",
                fineService.getUserFines(user.getId()));

        return "user/fines";
    }

    @GetMapping("/admin/fines")
    public String allFines(Model model) {

        model.addAttribute("fines", fineService.getAllFines());
        model.addAttribute("unpaidFines", fineService.getUnpaidFines());

        return "admin/fines/list";
    }

    @PostMapping("/admin/fines/{fineId}/paid")
    public String markAsPaid(
            @PathVariable Long fineId,
            RedirectAttributes redirectAttributes) {

        try {
            fineService.markFineAsPaid(fineId);

            redirectAttributes.addFlashAttribute(
                    "success", "Fine marked as paid successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/fines";
    }

    @PostMapping("/admin/fines/{fineId}/waive")
    public String waiveFine(
            @PathVariable Long fineId,
            RedirectAttributes redirectAttributes) {

        try {
            fineService.waiveFine(fineId);

            redirectAttributes.addFlashAttribute(
                    "success", "Fine waived successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/fines";
    }

    private LibraryUser getLoggedInUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));
    }
}
