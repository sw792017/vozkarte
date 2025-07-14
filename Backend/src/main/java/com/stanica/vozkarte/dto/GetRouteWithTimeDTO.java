package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetRouteWithTimeDTO {
    private Long id;
    private String name;
    private String trainName;
    private LocalDateTime departureTime;
    private List<GetScheduleWithTimeDTO> SchedulesWithTimes;
    private List<GetLineDTO> lines;
}
