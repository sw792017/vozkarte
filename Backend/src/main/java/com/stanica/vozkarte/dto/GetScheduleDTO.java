package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetScheduleDTO {
    private Long id;
    private String stationName;
    private int sequenceNumber;
    private int availableSeatsClass1;
    private int availableSeatsClass2;
    private double distance;
    private double travelTimeToNextStation;
}
