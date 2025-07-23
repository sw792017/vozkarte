package com.stanica.vozkarte.dto;

import com.stanica.vozkarte.entity.TicketClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TicketBasicInfoDTO {
    private Long lineId;
    private boolean oneWay;
    private Long ticketClass;
    private int numberOfPassengers;
}
