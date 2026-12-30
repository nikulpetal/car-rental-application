package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter 
public class Maintenance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String type, description;
    private LocalDate maintenanceDate;
    private BigDecimal cost;
    private String status;
    private LocalDateTime createdAt = LocalDateTime.now();
    @ManyToOne(optional = false) private Vehicle vehicle;
}
