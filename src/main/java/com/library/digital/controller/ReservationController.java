
    package com.library.digital.controller;

    import com.library.digital.entity.LibraryUser;
    import com.library.digital.repository.LibraryUserRepository;
    import com.library.digital.service.ReservationService;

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
    @RequestMapping("/user/reservations")
    public class ReservationController {

        private final ReservationService reservationService;
        private final LibraryUserRepository userRepository;

        public ReservationController(
                ReservationService reservationService,
                LibraryUserRepository userRepository) {
            this.reservationService = reservationService;
            this.userRepository = userRepository;
        }

        @GetMapping
        public String myReservations(
                @AuthenticationPrincipal UserDetails principal,
                Model model) {

            LibraryUser user = getLoggedInUser(principal);

            model.addAttribute("reservations",
                    reservationService.getUserReservations(user.getId()));

            return "user/reservations";
        }

        @PostMapping("/create")
        public String createReservation(
                @RequestParam Long bookId,
                @AuthenticationPrincipal UserDetails principal,
                RedirectAttributes redirectAttributes) {

            try {
                LibraryUser user = getLoggedInUser(principal);

                reservationService.createReservation(user.getId(), bookId);

                redirectAttributes.addFlashAttribute(
                        "success", "Book reserved successfully.");

            } catch (IllegalArgumentException exception) {
                redirectAttributes.addFlashAttribute(
                        "error", exception.getMessage());
            }

            return "redirect:/user/reservations";
        }

        @PostMapping("/{reservationId}/fulfill")
        public String fulfillReservation(
                @PathVariable Long reservationId,
                @AuthenticationPrincipal UserDetails principal,
                RedirectAttributes redirectAttributes) {

            try {
                LibraryUser user = getLoggedInUser(principal);

                reservationService.fulfillReservation(
                        reservationId, user.getId());

                redirectAttributes.addFlashAttribute(
                        "success", "Reservation fulfilled. Book issued successfully.");

            } catch (IllegalArgumentException exception) {
                redirectAttributes.addFlashAttribute(
                        "error", exception.getMessage());
            }

            return "redirect:/user/reservations";
        }

        private LibraryUser getLoggedInUser(UserDetails principal) {
            return userRepository.findByEmail(principal.getUsername())
                    .orElseThrow(() ->
                            new IllegalArgumentException("User account not found."));
        }
    }
