package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequestDTO {
    private Long amount;//price/cena
    private Long quantity;
    private String name;
    private String currency;
    private String email;
    private Long ticketId;
    private Long ticketClass;
}
