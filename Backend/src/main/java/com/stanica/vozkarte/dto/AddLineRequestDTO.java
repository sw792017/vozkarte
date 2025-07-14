package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddLineRequestDTO {
    private Long routeId;
    private Long startStationId;
    private Long endStationId;
}