package com.stanica.vozkarte.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "train")
public class Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "seats_class_1")
    private int seatsClass1;

    @Column(name = "seats_class_2")
    private int seatsClass2;

    @Column(nullable = false)
    private double speed;
}