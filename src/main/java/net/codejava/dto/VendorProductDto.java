package net.codejava.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class VendorProductDto {
    private String name;
    private Double price;
    private String description;
    private Long categoryId;
    private MultipartFile img;
}
