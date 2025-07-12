package com.stanica.vozkarte.mapper;

import com.stanica.vozkarte.dto.StationDTO;
import com.stanica.vozkarte.entity.Station;

public class StationMapper {
    public static StationDTO StationtoStationDto(Station station) {
        if (station == null) {
            return null;
        }
        StationDTO stationDTO = new StationDTO();
        stationDTO.setId(station.getId());
        stationDTO.setName(station.getName());
        stationDTO.setX(station.getX());
        stationDTO.setY(station.getY());
        return stationDTO;
    }

    public static Station StationDtoToStation(StationDTO stationDTO) {
        if (stationDTO == null) {
            return null;
        }
        Station station = new Station();
        station.setId(stationDTO.getId());
        station.setName(stationDTO.getName());
        station.setX(stationDTO.getX());
        station.setY(stationDTO.getY());
        return station;
    }
}
