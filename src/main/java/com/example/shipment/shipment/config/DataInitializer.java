package com.example.shipment.shipment.config;

import com.example.shipment.shipment.entity.Role;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .Email("admin@shipment.com")
                    .phoneNumber("1234567890")
                    .address("System Address")
                    .city("Admin City")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user created: admin / admin123");
        }

        if (userRepository.findByUsername("ops").isEmpty()) {
            User ops = User.builder()
                    .username("ops")
                    .password(passwordEncoder.encode("ops123"))
                    .Email("ops@shipment.com")
                    .phoneNumber("1234567891")
                    .address("OPS Address")
                    .city("OPS City")
                    .role(Role.OPS)
                    .build();
            userRepository.save(ops);
            System.out.println("Default OPS user created: ops / ops123");
        }
    }
}
