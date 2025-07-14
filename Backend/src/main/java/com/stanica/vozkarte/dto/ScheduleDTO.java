package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDTO {
    private Long id;
    private int redniBroj;
    private int sedistaKlasa1;
    private int sedistaKlasa2;
    private Long mesto;
    private double udaljenost;
    private double vreme;
}
