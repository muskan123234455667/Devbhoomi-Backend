package net.codejava.controller;

import lombok.RequiredArgsConstructor;
import net.codejava.dto.AuthenticationRequest;
import net.codejava.dto.SignupRequest;
import net.codejava.entity.Order;
import net.codejava.entity.User;
import net.codejava.enums.OrderStatus;
import net.codejava.enums.UserRole;
import net.codejava.repository.OrderRepository;
import net.codejava.repository.UserRepository;
import net.codejava.utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email and password are required"));
        }

        if (userRepository.findFirstByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email already exists"));
        }

        String username = resolveUsername(request);
        if (userRepository.findFirstByUsername(username).isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Username already exists"));
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.CUSTOMER);

        User createdUser = userRepository.save(user);

        Order pendingOrder = new Order();
        pendingOrder.setAmount(0L);
        pendingOrder.setTotalAmount(0L);
        pendingOrder.setDiscount(0L);
        pendingOrder.setOrderStatus(OrderStatus.Pending);
        pendingOrder.setUser(createdUser);
        orderRepository.save(pendingOrder);

        return ResponseEntity.ok(
                Map.of("message", "User registered successfully")
        );
    }



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthenticationRequest authRequest) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    authRequest.getEmail(),
                                    authRequest.getPassword()
                            )
                    );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String jwt = jwtUtil.generateToken(userDetails.getUsername());

            User user = userRepository
                    .findFirstByEmail(authRequest.getEmail())
                    .orElseThrow();

            return ResponseEntity.ok(
                    Map.of(
                            "token", jwt,
                            "id", user.getId(),
                            "email", user.getEmail(),
                            "role", user.getRole().name()
                    )
            );

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid email or password"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Something went wrong"));
        }
    }


    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestParam String email) {

        return userRepository
                .findFirstByEmail(email)
                .map(user ->
                        ResponseEntity.ok(
                                Map.of(
                                        "id", user.getId(),
                                        "email", user.getEmail()
                                )
                        )
                )
                .orElse(ResponseEntity.notFound().build());
    }

    private String resolveUsername(SignupRequest request) {
        if (request.getName() != null && !request.getName().isBlank()) {
            return request.getName().trim();
        }

        String email = request.getEmail().trim();
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            return email.substring(0, atIndex);
        }

        return email;
    }
}
