package com.stanica.vozkarte.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QrDTO {
    private Long ticketId;

    private Long departureTime;

    private String startStation;
    private String endStation;

    private boolean returnTicket;
    private int numberOfPassengers;
    private String stripePaymentIntentId;
    private String status;
    private String train;
}