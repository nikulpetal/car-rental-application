package com.example.carrental.repository;
import com.example.carrental.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDate;
import java.util.*;
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
