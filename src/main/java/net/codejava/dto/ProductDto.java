package net.codejava.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ProductDto {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String categoryName;
    // For sending image back to frontend
    private byte[] byteImg;

    // For receiving image from frontend
    private MultipartFile img;

    private Long categoryId;
    private Long quantity;
}