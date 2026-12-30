package com.example.carrental.controller;
import com.example.carrental.repository.*;
import com.example.carrental.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.LocalDate;

@Controller @RequiredArgsConstructor
public class BookingController {
    private final BookingService service;
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;

    @GetMapping("/book/{id}")
    public String form(@PathVariable Long id, Model m) {
        m.addAttribute("v", vehicles.findById(id).orElseThrow(() -> new IllegalArgumentException("Vehicle not found.")));
        return "book";
    }

    @PostMapping("/book/{id}")
    public String book(@PathVariable Long id,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
                       @RequestParam String pickupLocation, @RequestParam String returnLocation,
                       @RequestParam(defaultValue = "") String notes, Principal who, RedirectAttributes ra) {
        var b = service.create(who.getName(), id, pickupDate, returnDate, pickupLocation, returnLocation, notes);
        ra.addFlashAttribute("msg", "Booking " + b.getBookingNumber() + " created. Pay to confirm it.");
        return "redirect:/bookings/" + b.getId() + "/pay";
    }

    @GetMapping("/my-bookings")
    public String mine(Principal who, Model m) {
        m.addAttribute("bookings", bookings.findByUserUsernameOrderByCreatedAtDesc(who.getName()));
        return "my-bookings";
    }

    @GetMapping("/bookings/{id}/pay")
    public String payment(@PathVariable Long id, Principal who, Model m) {
        var b = service.get(id, who.getName());
        if (!"PENDING".equals(b.getStatus())) return "redirect:/my-bookings";
        m.addAttribute("b", b);
        return "payment";
    }

    @PostMapping("/bookings/{id}/pay")
    public String pay(@PathVariable Long id, @RequestParam String method, Principal who) {
        service.pay(id, who.getName(), method);
        return "redirect:/bookings/" + id + "/receipt";
    }

    @GetMapping("/bookings/{id}/receipt")
    public String receipt(@PathVariable Long id, Principal who, Model m) {
        var b = service.get(id, who.getName());
        if (b.getPayment() == null) return "redirect:/my-bookings";
        m.addAttribute("b", b);
        return "receipt";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal who, RedirectAttributes ra) {
        service.cancel(id, who.getName());
        ra.addFlashAttribute("msg", "Booking cancelled.");
        return "redirect:/my-bookings";
    }
}
