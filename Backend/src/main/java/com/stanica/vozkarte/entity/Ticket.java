package com.stanica.vozkarte.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "line_id", nullable = false)
    private Line line;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user; // Može biti null ako nije ulogovan

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private TicketClass ticketClass;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Column( nullable = false)
    private String startStation;

    @Column( nullable = false)
    private String endStation;

    private double price;

    private int numberOfPassengers;

    private LocalDateTime purchaseTime;

    @Column(nullable = false)
    private boolean returnTicket; // Da li je povratna karta

    private String firstName;

    private String lastName;

    private LocalDate birthDate;

    private String email;

    private String phone;

    private TicketStatus status;

    private String stripePaymentIntentId;

    @Lob
    private byte[] qrCode;  // Čuva sliku QR koda
}