package com.stanica.vozkarte.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user;  // null ako kupac ne napravi nalog

    @ManyToOne
    private Schedule schedule;

    @ManyToOne
    private TrainClass trainClass;


    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String email;
    private String phone;

    private LocalDateTime purchaseTime;

    private boolean isReturnTicket; // opciono
}