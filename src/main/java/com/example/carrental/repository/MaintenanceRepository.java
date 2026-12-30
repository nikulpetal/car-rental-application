package com.example.carrental.repository;
import com.example.carrental.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDate;
import java.util.*;
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findAllByOrderByMaintenanceDateDesc();
    boolean existsByVehicleIdAndStatus(Long vehicleId, String status);
}
