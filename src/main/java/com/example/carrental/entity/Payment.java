package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter 
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String paymentId;
    private BigDecimal amount;
    private String currency = "INR";
    private String status, paymentMethod, transactionId, receiptUrl;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt = LocalDateTime.now();
    @OneToOne(mappedBy = "payment") private Booking booking;
}
