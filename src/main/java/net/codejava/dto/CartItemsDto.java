package net.codejava.dto;

import lombok.Data;

@Data
public class CartItemsDto {

    private Long id;

    private Long price;

    private Long quantity;
    private Long productId;
    private Long OrderId;
    private String ProductName;
    private byte[] ReturnedImg;
    private Long UserId;
}
