package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.TrainDTO;

import java.util.List;

public interface TrainService {
    TrainDTO createTrain(TrainDTO trainDTO);

    List<TrainDTO> getAllTrains();
}
