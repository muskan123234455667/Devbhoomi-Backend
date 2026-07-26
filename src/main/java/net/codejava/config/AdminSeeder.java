package net.codejava.config;

import net.codejava.entity.User;
import net.codejava.enums.UserRole;
import net.codejava.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public void run(String... args) {

        String email = "admin@test.com";
        String username = "admin";

        if (!userRepository.existsByEmail(email)) {

            User admin = new User();
            admin.setEmail(email);
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(UserRole.ADMIN);

            userRepository.save(admin);

            System.out.println("Admin created: admin@test.com / Admin@123");

        }   else {
            User admin = userRepository.findFirstByEmail(email).orElseThrow();

            admin.setUsername(admin.getUsername() == null || admin.getUsername().isBlank() ? username : admin.getUsername());
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(UserRole.ADMIN);

            userRepository.save(admin);

            System.out.println("Admin password reset to Admin@123");
        }
    }
}