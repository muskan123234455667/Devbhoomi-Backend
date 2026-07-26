package net.codejava.dto;

import lombok.Data;
import net.codejava.enums.VendorStatus;
import java.time.LocalDateTime;

@Data
public class VendorDto {
    private Long id;
    private Long userId;
    private String userEmail;
    private String businessName;
    private String phone;
    private String address;
    private String gstin;
    private VendorStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
}
