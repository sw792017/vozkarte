package com.stanica.vozkarte.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrainDTO {

    private Long id;
    private String name;
    private int seatsClass1;
    private int seatsClass2;
    private double speed;

    // Konstruktor bez argumenata
    public TrainDTO() {
    }

    // Konstruktor sa svim parametrima
    public TrainDTO(Long id, String name, int seatsClass1, int seatsClass2,  double speed) {
        this.id = id;
        this.name = name;
        this.seatsClass1 = seatsClass1;
        this.seatsClass2 = seatsClass2;
        this.speed = speed;
    }
}