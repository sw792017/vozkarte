package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.TrainDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TrainService {
    TrainDTO createTrain(TrainDTO trainDTO);

    List<TrainDTO> getAllTrains();

    Page<TrainDTO> getAllTrainsPage(Pageable pageable);
}
