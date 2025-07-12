package com.stanica.vozkarte.dto;

import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.TicketClass;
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

    private Long userId;           // ili UserDTO ako želiš detalje o korisniku
    private Long scheduleId;       // ili ScheduleDTO
    private Long ticketClassId;     // ili naziv klase ako ne treba ID

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String email;
    private String phone;

    private LocalDateTime purchaseTime;
    private boolean isReturnTicket;
}
