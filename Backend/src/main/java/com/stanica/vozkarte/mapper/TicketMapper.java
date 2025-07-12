package com.stanica.vozkarte.mapper;

/*
import com.stanica.vozkarte.dto.TicketDTO;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.TrainClass;
import com.stanica.vozkarte.entity.User;

import java.time.LocalDateTime;

public class TicketMapper {
    public static TicketDTO ticketToTicketDto(Ticket ticket){
        if (ticket == null) return null;

        TicketDTO dto = new TicketDTO();
        dto.setId(ticket.getId());
        dto.setUserId(ticket.getUser() != null ? ticket.getUser().getId() : null);
        dto.setScheduleId(ticket.getSchedule() != null ? ticket.getSchedule().getId() : null);
        dto.setTrainClassId(ticket.getTrainClass() != null ? ticket.getTrainClass().getId() : null);

        dto.setFirstName(ticket.getFirstName());
        dto.setLastName(ticket.getLastName());
        dto.setDateOfBirth(ticket.getDateOfBirth());
        dto.setEmail(ticket.getEmail());
        dto.setPhone(ticket.getPhone());
        dto.setPurchaseTime(ticket.getPurchaseTime());
        dto.setReturnTicket(ticket.isReturnTicket());

        return dto;
    }

    public static Ticket ticketDtoToTicket(
            TicketDTO dto,
            User user,
            Schedule schedule,
            TrainClass trainClass
    ) {
        if (dto == null) return null;

        return Ticket.builder()
                .id(dto.getId())
                .user(user)
                .schedule(schedule)
                .trainClass(trainClass)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .dateOfBirth(dto.getDateOfBirth())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .purchaseTime(dto.getPurchaseTime() != null ? dto.getPurchaseTime() : LocalDateTime.now())
                .isReturnTicket(dto.isReturnTicket())
                .build();
    }
}
*/