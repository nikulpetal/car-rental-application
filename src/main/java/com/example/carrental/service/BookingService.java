package com.example.carrental.service;
import com.example.carrental.entity.*;
import com.example.carrental.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class BookingService {
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final PaymentRepository payments;
    private final UserRepository users;

    public boolean isFree(Vehicle v, LocalDate from, LocalDate to) {
        return v.isAvailable() && "AVAILABLE".equals(v.getStatus()) && bookings.countOverlap(v.getId(), from, to) == 0;
    }

    public static void checkDates(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isBefore(LocalDate.now()) || to.isBefore(from))
            throw new IllegalArgumentException("Choose a valid pickup and return date.");
    }

    public Booking create(String username, Long vehicleId, LocalDate from, LocalDate to,
                          String pickup, String drop, String notes) {
        checkDates(from, to);
        Vehicle v = vehicles.lockById(vehicleId).orElseThrow(() -> new IllegalArgumentException("Vehicle not found."));
        if (!isFree(v, from, to)) throw new IllegalStateException("This vehicle is not available for those dates.");
        long days = Math.max(1, ChronoUnit.DAYS.between(from, to));
        Booking b = new Booking();
        b.setBookingNumber("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        b.setUser(users.findByUsername(username).orElseThrow());
        b.setVehicle(v);
        b.setPickupDate(from);
        b.setReturnDate(to);
        b.setPickupLocation(pickup);
        b.setReturnLocation(drop);
        b.setNotes(notes);
        b.setTotalAmount(v.getPricePerDay().multiply(BigDecimal.valueOf(days)).add(v.getSecurityDeposit()));
        return bookings.save(b);
    }

    /** Returns the booking only to its owner (or to an admin). */
    public Booking get(Long id, String username) {
        Booking b = bookings.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking not found."));
        boolean admin = users.findByUsername(username).orElseThrow().getRole() == User.Role.ADMIN;
        if (!admin && !b.getUser().getUsername().equals(username))
            throw new IllegalArgumentException("Booking not found.");
        return b;
    }

    public void pay(Long id, String username, String method) {
        Booking b = get(id, username);
        vehicles.lockById(b.getVehicle().getId());
        if (!"PENDING".equals(b.getStatus()) || !"UNPAID".equals(b.getPaymentStatus()))
            throw new IllegalStateException("This booking cannot be paid.");
        if (!List.of("RAZORPAY", "STRIPE").contains(method))
            throw new IllegalArgumentException("Unknown payment method.");
        Payment p = new Payment();
        p.setPaymentId("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setTransactionId("TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        p.setAmount(b.getTotalAmount());
        p.setPaymentMethod(method);
        p.setStatus("SUCCESS");
        p.setPaidAt(LocalDateTime.now());
        p.setReceiptUrl("/bookings/" + id + "/receipt");
        b.setPayment(payments.save(p));
        b.setPaymentMethod(method);
        b.setPaymentStatus("PAID");
        b.setStatus("CONFIRMED");
    }

    public void cancel(Long id, String username) {
        Booking b = get(id, username);
        if (!List.of("PENDING", "CONFIRMED").contains(b.getStatus()) || b.getPickupDate().isBefore(LocalDate.now()))
            throw new IllegalStateException("This booking can no longer be cancelled.");
        changeStatus(b, "CANCELLED");
    }

    public void updateStatus(Long id, String status) {
        Booking b = bookings.findById(id).orElseThrow();
        if (List.of("CANCELLED", "COMPLETED").contains(b.getStatus())
                || !List.of("PENDING", "CONFIRMED", "ACTIVE", "COMPLETED", "CANCELLED").contains(status))
            throw new IllegalStateException("That status change is not allowed.");
        changeStatus(b, status);
    }

    private void changeStatus(Booking b, String status) {
        b.setStatus(status);
        if ("CANCELLED".equals(status) && "PAID".equals(b.getPaymentStatus())) {
            b.setPaymentStatus("REFUNDED");
            b.getPayment().setStatus("REFUNDED");
        }
    }
}
