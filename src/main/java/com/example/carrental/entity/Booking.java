package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter 
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String bookingNumber;
    private LocalDate pickupDate, returnDate;
    private String pickupLocation, returnLocation;
    private BigDecimal totalAmount;
    private String status = "PENDING";
    private String paymentStatus = "UNPAID";
    private String paymentMethod;
    @Column(length = 500) private String notes;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    @ManyToOne(optional = false) private User user;
    @ManyToOne(optional = false) private Vehicle vehicle;
    @OneToOne @JoinColumn(name = "payment_id") private Payment payment;
    @PreUpdate void touch() { updatedAt = LocalDateTime.now(); }
}
