package net.codejava.service.auth;

import jakarta.annotation.PostConstruct;
import net.codejava.dto.SignupRequest;
import net.codejava.dto.UserDto;
import net.codejava.entity.Order;
import net.codejava.entity.User;
import net.codejava.enums.OrderStatus;
import net.codejava.enums.UserRole;
import net.codejava.repository.OrderRepository;
import net.codejava.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Autowired
    private OrderRepository orderRepository;

    @Override
    public UserDto createUser(SignupRequest signupRequest) {

        User user = new User();
        user.setEmail(signupRequest.getEmail());
        user.setUsername(signupRequest.getName());
        user.setPassword(bCryptPasswordEncoder.encode(signupRequest.getPassword()));
        user.setRole(UserRole.CUSTOMER);

        User createdUser = userRepository.save(user);
        Order order=new Order();
        order.setAmount(0L);
        order.setTotalAmount(0L);
        order.setDiscount(0L);
        order.setUser(createdUser);
        order.setOrderStatus(OrderStatus.Pending);
        orderRepository.save(order);

        UserDto dto = new UserDto();
        dto.setId(createdUser.getId());
        dto.setEmail(createdUser.getEmail());
        dto.setUsername(createdUser.getUsername());
        dto.setRole(createdUser.getRole());

        return dto; // ✅ return populated DTO
    }

    @Override
    public Boolean hasUserWithUsername(String username) {
        return userRepository.findFirstByUsername(username).isPresent();
    }

    @Override
    public Boolean hasUserWithEmail(String email) {
        return userRepository.findFirstByEmail(email).isPresent();
    }

    @PostConstruct
    public void createAdminAccount() {
        User adminAccount = userRepository.findByRole(UserRole.ADMIN);
        if (adminAccount == null) {
            User user = new User();
            user.setEmail("admin@test.com");
            user.setUsername("Admin@123");

            user.setPassword(bCryptPasswordEncoder.encode("Admin@123"));
            user.setRole(UserRole.ADMIN);
            userRepository.save(user);
        }
    }
}