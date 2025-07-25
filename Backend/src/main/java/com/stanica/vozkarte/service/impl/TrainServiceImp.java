package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.TrainDTO;
import com.stanica.vozkarte.entity.Train;
import com.stanica.vozkarte.exception.TrainAlreadyExistsException;
import com.stanica.vozkarte.mapper.TrainMapper;
import com.stanica.vozkarte.repository.TrainRepository;
import com.stanica.vozkarte.service.TrainService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TrainServiceImp implements TrainService {

    @Autowired
    private TrainRepository trainRepository;

    public TrainDTO createTrain(TrainDTO trainDTO) {
        // Proveravamo da li postoji Train sa istim imenom
        if (trainRepository.existsByName(trainDTO.getName())) {
            throw new TrainAlreadyExistsException("Voz sa tim imenom već postoji.");
        }

        // Mapiramo DTO u Entitet
        Train train = TrainMapper.TrainDtoToTrain(trainDTO);

        // Snimamo Train u bazu
        Train savedTrain = trainRepository.save(train);

        // Vraćamo DTO objekat sa snimljenim podacima
        return TrainMapper.TrainToTrainDto(savedTrain);
    }

    @Override
    public List<TrainDTO> getAllTrains() {
        List<Train> trains = trainRepository.findAll();
        return trains.stream()
                .map(TrainMapper::TrainToTrainDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<TrainDTO> getAllTrainsPage(Pageable pageable){
        return trainRepository.findAll(pageable)
                .map(TrainMapper::TrainToTrainDto);
    }
}
