package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrainDTO {

    private Long id;
    private String name;
    private int seatsClass1;
    private int seatsClass2;
    private double speed;
}