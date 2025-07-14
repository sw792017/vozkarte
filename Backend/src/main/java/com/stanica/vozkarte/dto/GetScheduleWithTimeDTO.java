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
public class GetScheduleWithTimeDTO {
    private Long id;
    private String stationName;
    private Integer sequenceNumber;
    private LocalDateTime arrivalTimeAtStation;
}