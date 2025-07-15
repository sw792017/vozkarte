package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilterDTO {
    private Long startStationId;  // ID stanice OD
    private Long endStationId;    // ID stanice DO
    private LocalDate travelDate; // Datum putovanja
    private Integer pageNumber;   // Broj stranice
    private Integer pageSize;     // Broj elemenata po stranici
}