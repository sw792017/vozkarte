package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineDTO {
    private Long id;
    private String pocetnaStanica;
    private String krajnaStanica;
    private LocalDateTime vremeKretanja;
    private LocalDateTime vremeDolaska;
    private double razdaljina;
}
