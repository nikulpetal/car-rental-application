package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter 
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String brand;
    @NotBlank private String model;
    @NotNull @Min(1990) @Max(2030) private Integer year;
    private String color;
    @NotBlank @Column(unique = true) private String licensePlate;
    private String fuelType, transmission;
    @NotNull @Min(1) @Max(60) private Integer seats;
    private String category;
    @NotNull @DecimalMin("1") private BigDecimal pricePerDay;
    @DecimalMin("0") private BigDecimal pricePerHour;
    @NotNull @DecimalMin("0") private BigDecimal securityDeposit;
    @Column(length = 1000) @Size(max = 1000) private String description;
    @Column(length = 500) private String imageUrl;
    private boolean isAvailable = true;
    private String status = "AVAILABLE";
    private double rating;
    private int totalReviews;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate void touch() { updatedAt = LocalDateTime.now(); }
}
