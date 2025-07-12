package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RasporedDTO {
    private Long mesto;
    private double udaljenost;
    private double vreme;
}
