package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.RouteDTO;
import com.stanica.vozkarte.dto.StationDTO;
import com.stanica.vozkarte.dto.TrainDTO;
import com.stanica.vozkarte.entity.Station;

import java.util.List;

public interface StationService {
    Station getStationById(Long id);
    StationDTO createStation(StationDTO stationDTO);
    List<StationDTO> getAllStations();

}
