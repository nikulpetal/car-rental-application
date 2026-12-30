package com.example.carrental.config;
import com.example.carrental.entity.*;
import com.example.carrental.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component @RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final VehicleRepository vehicles;
    private final PasswordEncoder encoder;
    @Value("${app.admin.password}") private String adminPassword;

    public void run(String... args) {
        if (!users.existsByUsername("admin")) {
            User u = new User();
            u.setUsername("admin");
            u.setEmail("admin@carrental.local");
            u.setPassword(encoder.encode(adminPassword));
            u.setFirstName("System");
            u.setLastName("Admin");
            u.setRole(User.Role.ADMIN);
            users.save(u);
        }
        if (vehicles.count() == 0) {
            add("Maruti Suzuki", "Swift", "GJ02AB1001", "Hatchback", "Petrol", "Manual", 5, 1500,
                    "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=800&q=80");
            add("Hyundai", "Creta", "GJ02AB1002", "SUV", "Diesel", "Automatic", 5, 3000,
                    "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?auto=format&fit=crop&w=800&q=80");
            add("Honda", "City", "GJ02AB1003", "Sedan", "Petrol", "Automatic", 5, 2500,
                    "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=800&q=80");
            add("Tata", "Nexon EV", "GJ02AB1004", "SUV", "Electric", "Automatic", 5, 2800,
                    "https://images.unsplash.com/photo-1593941707882-a5bba14938c7?auto=format&fit=crop&w=800&q=80");
            add("Toyota", "Innova Crysta", "GJ02AB1005", "MUV", "Diesel", "Manual", 7, 3500,
                    "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=800&q=80");
        }
    }

    private void add(String brand, String model, String plate, String category, String fuel,
                     String trans, int seats, int price, String imageUrl) {
        Vehicle v = new Vehicle();
        v.setBrand(brand); v.setModel(model); v.setLicensePlate(plate); v.setCategory(category);
        v.setFuelType(fuel); v.setTransmission(trans); v.setSeats(seats);
        v.setYear(2024); v.setColor("White");
        v.setPricePerDay(BigDecimal.valueOf(price));
        v.setPricePerHour(BigDecimal.valueOf(price / 10));
        v.setSecurityDeposit(BigDecimal.valueOf(2000));
        v.setImageUrl(imageUrl);
        v.setDescription("Well maintained " + brand + " " + model + " for city and highway trips.");
        vehicles.save(v);
    }
}