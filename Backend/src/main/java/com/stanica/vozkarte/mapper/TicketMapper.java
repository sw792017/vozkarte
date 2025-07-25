package com.stanica.vozkarte.mapper;


import com.stanica.vozkarte.dto.QrDTO;
import com.stanica.vozkarte.dto.TicketDTO;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class TicketMapper {
    public QrDTO mapToQrDTO(Ticket ticket) {
        QrDTO dto = new QrDTO();
        dto.setTicketId(ticket.getId());
        dto.setDepartureTime(ticket.getDepartureTime().atZone(ZoneId.systemDefault()).toEpochSecond());
        dto.setStartStation(ticket.getStartStation());
        dto.setEndStation(ticket.getEndStation());
        dto.setReturnTicket(ticket.isReturnTicket());
        dto.setNumberOfPassengers(ticket.getNumberOfPassengers());
        dto.setStripePaymentIntentId(ticket.getStripePaymentIntentId());
        dto.setStatus(ticket.getStatus().name());
        dto.setTrain(ticket.getLine().getRoute().getTrain().getName());
        return dto;
    }

    public TicketDTO mapToTicketDTO(Ticket ticket) {
        TicketDTO dto = new TicketDTO();
        dto.setId(ticket.getId());
        dto.setDistance(ticket.getLine().getDistance());
        dto.setUserImeIPrezime(ticket.getUser() != null
                ? ticket.getUser().getFirstName() + " " + ticket.getUser().getLastName()
                : null);
        dto.setTicketClass(ticket.getTicketClass().getName());

        dto.setDepartureTime(ticket.getDepartureTime());
        dto.setArrivalTime(ticket.getArrivalTime());
        dto.setStartStation(ticket.getStartStation());
        dto.setEndStation(ticket.getEndStation());
        dto.setPrice(ticket.getPrice());
        dto.setNumberOfPassengers(ticket.getNumberOfPassengers());

        dto.setFirstName(ticket.getFirstName());
        dto.setLastName(ticket.getLastName());
        dto.setDateOfBirth(ticket.getBirthDate());
        dto.setEmail(ticket.getEmail());
        dto.setPhone(ticket.getPhone());

        dto.setPurchaseTime(ticket.getPurchaseTime());
        dto.setReturnTicket(ticket.isReturnTicket());
        dto.setStatus(ticket.getStatus());
        dto.setStripePaymentIntentId(ticket.getStripePaymentIntentId());

        dto.setQrCode(ticket.getQrCode()); // Base64 će frontend konvertovati

        return dto;
    }
}
