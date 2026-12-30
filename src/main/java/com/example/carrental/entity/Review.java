package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter 
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private int rating;
    @Column(length = 1000) private String comment;
    private LocalDateTime createdAt = LocalDateTime.now();
    @ManyToOne(optional = false) private User user;
    @ManyToOne(optional = false) private Vehicle vehicle;
}
