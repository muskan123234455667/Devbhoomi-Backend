package net.codejava.service.auth;

import net.codejava.dto.SignupRequest;
import net.codejava.dto.UserDto;

public interface AuthService {
    UserDto createUser(SignupRequest signupRequest);

    // =========================
    // CHECK USER EXISTS (EMAIL)
    // =========================
    Boolean hasUserWithEmail(String email);

    Boolean hasUserWithUsername(String Username);
}
