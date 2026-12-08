
package com.library.digital.controller;

import com.library.digital.repository.BookRepository;
import com.library.digital.repository.LibraryUserRepository;
import com.library.digital.service.ReservationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookRepository bookRepository;
    private final LibraryUserRepository userRepository;
    private final ReservationService reservationService;

    public AdminController(
            BookRepository bookRepository,
            LibraryUserRepository userRepository,
            ReservationService reservationService) {

        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.reservationService = reservationService;
    }

    @GetMapping
    public String adminHome() { 
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("totalBooks", bookRepository.count());
        model.addAttribute("totalMembers", userRepository.count());

        model.addAttribute("pendingReservations",
                reservationService.getReservationsByStatus("PENDING").size());

        model.addAttribute("approvedReservations",
                reservationService.getReservationsByStatus("APPROVED").size());

        return "admin/dashboard";
    }

    @GetMapping("/reservations")
    public String reservations(Model model) {

        model.addAttribute("pendingReservations",
                reservationService.getReservationsByStatus("PENDING"));

        model.addAttribute("approvedReservations",
                reservationService.getReservationsByStatus("APPROVED"));

        model.addAttribute("readyReservations",
                reservationService.getReservationsByStatus("READY_FOR_PICKUP"));

        return "admin/reservations/list";
    }

    @PostMapping("/reservations/{id}/approve")
    public String approveReservation(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            reservationService.approveReservation(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation approved successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/reservations";
    }

    @PostMapping("/reservations/{id}/ready")
    public String markReady(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            reservationService.markReadyForPickup(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation marked ready for pickup.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/reservations";
    }

    @PostMapping("/reservations/{id}/reject")
    public String rejectReservation(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            reservationService.rejectReservation(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation rejected successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());
        }

        return "redirect:/admin/reservations";
    }
}

