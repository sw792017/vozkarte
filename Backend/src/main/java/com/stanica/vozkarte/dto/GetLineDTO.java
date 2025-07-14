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
public class GetLineDTO {
    private Long id;
    private String startStationName;
    private String endStationName;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    // Getteri i setteri
}