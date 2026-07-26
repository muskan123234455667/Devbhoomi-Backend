package net.codejava.dto;

import lombok.Data;

@Data
public class VendorRegisterRequest {
    private String businessName;
    private String phone;
    private String address;
    private String gstin;
}
