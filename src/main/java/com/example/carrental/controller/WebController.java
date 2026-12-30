package com.example.carrental.controller;
import com.example.carrental.entity.*;
import com.example.carrental.repository.*;
import com.example.carrental.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.LocalDate;

@Controller @RequiredArgsConstructor
public class WebController {
    private final VehicleRepository vehicles;
    private final ReviewRepository reviews;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final BookingService bookingService;

    @Getter @Setter
    public static class RegisterForm {
        @NotBlank @Size(min = 3, max = 30) private String username;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6, max = 60) private String password;
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @Pattern(regexp = "\\d{10}", message = "Enter 10 digits") private String phone;
        @NotBlank private String address;
        @NotBlank private String driversLicense;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String fuel,
                       @RequestParam(defaultValue = "") String trans,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model m) {
        var list = vehicles.search(q.trim(), category, fuel, trans);
        if (from != null || to != null) {
            try {
                BookingService.checkDates(from, to);
                list = list.stream().filter(v -> bookingService.isFree(v, from, to)).toList();
            } catch (IllegalArgumentException e) { m.addAttribute("err", e.getMessage()); }
        }
        m.addAttribute("vehicles", list);
        return "index";
    }

    @GetMapping("/vehicles/{id}")
    public String detail(@PathVariable Long id, Model m) {
        m.addAttribute("v", vehicles.findById(id).orElseThrow(() -> new IllegalArgumentException("Vehicle not found.")));
        m.addAttribute("reviews", reviews.findByVehicleIdOrderByCreatedAtDesc(id));
        return "vehicle-detail";
    }

    @PostMapping("/vehicles/{id}/reviews") @Transactional
    public String review(@PathVariable Long id, @RequestParam int rating, @RequestParam String comment,
                         Principal who, RedirectAttributes ra) {
        Vehicle v = vehicles.lockById(id).orElseThrow();
        User u = users.findByUsername(who.getName()).orElseThrow();
        if (rating < 1 || rating > 5 || comment.isBlank() || comment.length() > 1000)
            ra.addFlashAttribute("err", "Give a rating from 1 to 5 and a short comment.");
        else if (reviews.existsByVehicleIdAndUserId(id, u.getId()))
            ra.addFlashAttribute("err", "You have already reviewed this vehicle.");
        else {
            Review r = new Review();
            r.setUser(u); r.setVehicle(v); r.setRating(rating); r.setComment(comment.trim());
            reviews.save(r);
            var all = reviews.findByVehicleIdOrderByCreatedAtDesc(id);
            v.setTotalReviews(all.size());
            v.setRating(Math.round(all.stream().mapToInt(Review::getRating).average().orElse(0) * 10) / 10.0);
            ra.addFlashAttribute("msg", "Review added.");
        }
        return "redirect:/vehicles/" + id;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerPage(@ModelAttribute("form") RegisterForm form) { return "register"; }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm f, BindingResult br, RedirectAttributes ra) {
        if (users.existsByUsername(f.getUsername())) br.rejectValue("username", "dup", "Username already taken");
        if (users.existsByEmail(f.getEmail())) br.rejectValue("email", "dup", "Email already registered");
        if (br.hasErrors()) return "register";
        User u = new User();
        org.springframework.beans.BeanUtils.copyProperties(f, u, "password");
        u.setPassword(encoder.encode(f.getPassword()));
        users.save(u);
        ra.addFlashAttribute("msg", "Account created. Please log in.");
        return "redirect:/login";
    }
}
