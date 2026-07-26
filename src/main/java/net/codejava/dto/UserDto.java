package net.codejava.dto;

import lombok.Data;
import net.codejava.enums.UserRole;

@Data

public class UserDto {
    private Long id;
    private String email;
    private String username;
    private UserRole role;

}
