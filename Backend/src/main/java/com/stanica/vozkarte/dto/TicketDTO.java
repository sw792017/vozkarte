package com.stanica.vozkarte.dto;

import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.TicketClass;
import com.stanica.vozkarte.entity.TicketStatus;
import com.stanica.vozkarte.entity.User;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private Long id;

    private double distance;//iz ticket.GetLine().getDistance()

    private String userImeIPrezime; // iz ticket.GetUser().getFirstName() + " " + ticket.GetUser().getLastName()
    private String ticketClass;     // iz ticket.GetTicketClass().name()

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String startStation;
    private String endStation;
    private double price;
    private int numberOfPassengers;


    private String firstName; //odvojeno od ticket.GetUser(), ovo je od ticket.GetFirstName()
    private String lastName;
    private LocalDate dateOfBirth;
    private String email;
    private String phone;

    private LocalDateTime purchaseTime;
    private boolean isReturnTicket;
    private TicketStatus status; // iz ticket.getStatus().name()
    private String stripePaymentIntentId;

    private byte[] qrCode;  // QR kod (PNG)
}
