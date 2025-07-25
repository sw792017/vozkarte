package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.StationDTO;
import com.stanica.vozkarte.entity.Station;
import com.stanica.vozkarte.exception.StationAlreadyExistsException;
import com.stanica.vozkarte.repository.StationRepository;
import com.stanica.vozkarte.repository.TrainRepository;
import com.stanica.vozkarte.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.stanica.vozkarte.mapper.StationMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StationServiceImpl implements StationService {

    @Autowired
    private StationRepository stationRepository;
    @Autowired
    private TrainRepository trainRepository;

    @Override
    public Station getStationById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stanica sa ID " + id + " nije pronađena"));
    }

    @Override
    public StationDTO createStation(StationDTO stationDTO) {
        // Proveravamo da li postoji stanica sa istim imenom
        if (stationRepository.existsByName(stationDTO.getName())) {
            throw new StationAlreadyExistsException("Stanica sa tim imenom već postoji.");
        }

        Station station = StationMapper.StationDtoToStation(stationDTO);
        Station savedStation = stationRepository.save(station);
        return StationMapper.StationtoStationDto(savedStation);
    }

    @Override
    public List<StationDTO> getAllStations() {
        List<Station> stations = stationRepository.findAll();
        return stations.stream()
                .map(StationMapper::StationtoStationDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<StationDTO> getAllStationsPage(Pageable pageable){
        return stationRepository.findAll(pageable).map(StationMapper::StationtoStationDto);
    }


}
