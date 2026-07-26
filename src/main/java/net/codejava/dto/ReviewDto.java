package net.codejava.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ReviewDto {

    private Long id;
    private Long rating;
    private String description;

    // image from frontend/postman
    private MultipartFile img;

    // image returned from backend
    private byte[] returnedImg;

    private Long userId;
    private Long productId;
    private String username;
}