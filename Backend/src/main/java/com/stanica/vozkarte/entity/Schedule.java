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
@Table(name = "schedule")
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber; // Redni broj stanice u ruti

    @Column(name = "available_seats_class_1")
    private int availableSeatsClass1;

    @Column(name = "available_seats_class_2")
    private int availableSeatsClass2;

    private double distance; // Razdaljina između trenutne stanice i sledeće

    @Column(name = "travel_time_to_next_station")
    private double travelTimeToNextStation; // Vreme putovanja do sledeće stanice u minutama
}