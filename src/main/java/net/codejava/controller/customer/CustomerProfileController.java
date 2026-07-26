package net.codejava.controller.customer;

import lombok.RequiredArgsConstructor;
import net.codejava.entity.User;
import net.codejava.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer/profile")
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerProfileController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getProfile(@RequestParam Long userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(Map.of(
                        "id", user.getId(),
                        "name", user.getUsername(),
                        "email", user.getEmail(),
                        "role", user.getRole().name()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@RequestParam Long userId, @RequestBody Map<String, String> updates) {
        return userRepository.findById(userId)
                .map(user -> {
                    if (updates.containsKey("name")) {
                        user.setUsername(updates.get("name"));
                    }
                    if (updates.containsKey("email")) {
                        user.setEmail(updates.get("email"));
                    }
                    userRepository.save(user);
                    return ResponseEntity.ok(Map.of("message", "Profile updated"));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

