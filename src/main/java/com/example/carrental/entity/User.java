package com.example.carrental.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Getter @Setter @Table(name="users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    public enum Role { CUSTOMER, ADMIN }
    @Column(unique = true, nullable = false) private String username;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String password;
    private String firstName, lastName, phone, address, driversLicense;
    @Enumerated(EnumType.STRING) @Column(length = 20) private Role role = Role.CUSTOMER;
    private boolean isActive = true;
    private LocalDateTime createdAt = LocalDateTime.now();
}
