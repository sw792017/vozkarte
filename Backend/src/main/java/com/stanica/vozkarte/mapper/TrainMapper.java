package com.stanica.vozkarte.mapper;

import com.stanica.vozkarte.dto.TrainDTO;
import com.stanica.vozkarte.entity.Train;

public class TrainMapper {
    public static TrainDTO TrainToTrainDto(Train train) {
        return new TrainDTO(
                train.getId(),
                train.getName(),
                train.getSeatsClass1(),
                train.getSeatsClass2(),
                train.getSpeed()
        );
    }

    // Možeš koristiti metod za mapiranje DTO nazad u entitet
    public static Train TrainDtoToTrain(TrainDTO trainDTO) {
        Train train = new Train();
        train.setId(trainDTO.getId());
        train.setName(trainDTO.getName());
        train.setSeatsClass1(trainDTO.getSeatsClass1());
        train.setSeatsClass2(trainDTO.getSeatsClass2());
        train.setSpeed(trainDTO.getSpeed());
        return train;
    }
}
