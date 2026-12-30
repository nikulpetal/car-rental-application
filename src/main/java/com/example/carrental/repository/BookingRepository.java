package com.example.carrental.repository;
import com.example.carrental.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDate;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
        select count(b) from Booking b where b.vehicle.id = :vehicleId
        and b.status in ('PENDING','CONFIRMED','ACTIVE')
        and b.pickupDate <= :end and b.returnDate >= :start""")
    long countOverlap(Long vehicleId, LocalDate start, LocalDate end);
    List<Booking> findByUserUsernameOrderByCreatedAtDesc(String username);
    List<Booking> findAllByOrderByCreatedAtDesc();
}
