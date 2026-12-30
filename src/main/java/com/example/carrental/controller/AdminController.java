package com.example.carrental.controller;
import com.example.carrental.entity.*;
import com.example.carrental.repository.*;
import com.example.carrental.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;

@Controller @RequiredArgsConstructor @RequestMapping("/admin")
public class AdminController {
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final MaintenanceRepository maintenance;
    private final UserRepository users;
    private final BookingService service;

    @GetMapping
    public String dashboard(Model m) {
        var all = bookings.findAllByOrderByCreatedAtDesc();
        m.addAttribute("bookings", all);
        m.addAttribute("vehicleCount", vehicles.count());
        m.addAttribute("userCount", users.count());
        m.addAttribute("revenue", all.stream().filter(b -> "PAID".equals(b.getPaymentStatus()))
                .map(Booking::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "admin/dashboard";
    }

    @PostMapping("/bookings/{id}/status")
    public String status(@PathVariable Long id, @RequestParam String status, RedirectAttributes ra) {
        service.updateStatus(id, status);
        ra.addFlashAttribute("msg", "Status updated.");
        return "redirect:/admin";
    }

    @GetMapping("/vehicles")
    public String fleet(@RequestParam(required = false) Long edit, Model m) {
        m.addAttribute("form", edit == null ? new Vehicle() : vehicles.findById(edit).orElseThrow());
        m.addAttribute("vehicles", vehicles.findAll());
        return "admin/vehicles";
    }

    @PostMapping("/vehicles")
    public String save(@Valid @ModelAttribute("form") Vehicle form, BindingResult br, Model m, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            Vehicle v = form.getId() == null ? new Vehicle() : vehicles.findById(form.getId()).orElseThrow();
            BeanUtils.copyProperties(form, v, "id", "rating", "totalReviews", "createdAt", "updatedAt");
            try {
                vehicles.saveAndFlush(v);
                ra.addFlashAttribute("msg", "Vehicle saved.");
                return "redirect:/admin/vehicles";
            } catch (DataIntegrityViolationException e) {
                br.rejectValue("licensePlate", "dup", "This license plate already exists");
            }
        }
        m.addAttribute("vehicles", vehicles.findAll());
        return "admin/vehicles";
    }

    /** Soft delete, so old bookings and receipts keep working. */
    @PostMapping("/vehicles/{id}/delete") @Transactional
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Vehicle v = vehicles.findById(id).orElseThrow();
        v.setStatus("RETIRED");
        v.setAvailable(false);
        ra.addFlashAttribute("msg", "Vehicle removed from the catalog.");
        return "redirect:/admin/vehicles";
    }

    @GetMapping("/maintenance")
    public String records(Model m) {
        m.addAttribute("records", maintenance.findAllByOrderByMaintenanceDateDesc());
        m.addAttribute("vehicles", vehicles.findAll());
        return "admin/maintenance";
    }

    @PostMapping("/maintenance") @Transactional
    public String add(@RequestParam Long vehicleId, @RequestParam String type, @RequestParam String description,
                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate maintenanceDate,
                      @RequestParam BigDecimal cost, @RequestParam String status, RedirectAttributes ra) {
        if (cost.signum() < 0) throw new IllegalArgumentException("Cost cannot be negative.");
        Maintenance r = new Maintenance();
        r.setVehicle(vehicles.findById(vehicleId).orElseThrow());
        r.setType(type); r.setDescription(description); r.setMaintenanceDate(maintenanceDate);
        r.setCost(cost); r.setStatus(status);
        maintenance.save(r);
        sync(r.getVehicle());
        ra.addFlashAttribute("msg", "Maintenance record added.");
        return "redirect:/admin/maintenance";
    }

    @PostMapping("/maintenance/{id}/complete") @Transactional
    public String complete(@PathVariable Long id) {
        Maintenance r = maintenance.findById(id).orElseThrow();
        r.setStatus("COMPLETED");
        sync(r.getVehicle());
        return "redirect:/admin/maintenance";
    }

    @PostMapping("/maintenance/{id}/delete") @Transactional
    public String remove(@PathVariable Long id) {
        Maintenance r = maintenance.findById(id).orElseThrow();
        maintenance.delete(r);
        sync(r.getVehicle());
        return "redirect:/admin/maintenance";
    }

    private void sync(Vehicle v) {
        if ("RETIRED".equals(v.getStatus())) return;
        boolean busy = maintenance.existsByVehicleIdAndStatus(v.getId(), "IN_PROGRESS");
        v.setStatus(busy ? "MAINTENANCE" : "AVAILABLE");
        v.setAvailable(!busy);
    }
}
