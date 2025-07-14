package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RouteDTO {
    private Long voz;
    private String imeRute;
    private String vremedatumPolaska;
    private List<ScheduleDTO> stanice;
    private List<LineDTO> linije;

}
