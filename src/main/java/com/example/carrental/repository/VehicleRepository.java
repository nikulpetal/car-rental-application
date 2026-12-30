package com.example.carrental.repository;
import com.example.carrental.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDate;
import java.util.*;
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    @Query("""
        select v from Vehicle v where v.status <> 'RETIRED'
        and (:q = '' or lower(concat(v.brand, ' ', v.model)) like lower(concat('%', :q, '%')))
        and (:category = '' or v.category = :category)
        and (:fuel = '' or v.fuelType = :fuel)
        and (:trans = '' or v.transmission = :trans)""")
    List<Vehicle> search(String q, String category, String fuel, String trans);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> lockById(Long id);
}
