package com.stanica.vozkarte.mapper;

import com.stanica.vozkarte.dto.LineDTO;
import com.stanica.vozkarte.entity.Line;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Station;

public class LineMapper {

    public static LineDTO LineToLineDTO(Line line) {
        if (line == null) {
            return null;
        }

        LineDTO lineDTO = new LineDTO();

        // Mapiranje podataka iz Line entiteta u DTO
        lineDTO.setId(line.getId());
        lineDTO.setPocetnaStanica(line.getStartStation().getName());  // Pretpostavljamo da se ime stanice nalazi u `startStation`
        lineDTO.setKrajnaStanica(line.getEndStation().getName());     // Pretpostavljamo da se ime stanice nalazi u `endStation`
        lineDTO.setVremeKretanja(line.getDepartureTime());            // Preuzimanje vremena kretanja
        lineDTO.setVremeDolaska(line.getArrivalTime());              // Preuzimanje vremena dolaska

        return lineDTO;
    }

    public static Line LineDTOToLine(LineDTO lineDTO, Route route, Station startStation, Station endStation) {
        if (lineDTO == null) {
            return null;
        }

        Line line = new Line();

        // Mapiranje podataka iz LineDTO u Line entitet
        line.setId(lineDTO.getId());  // Ako postoji ID, postavljamo ga
        line.setRoute(route);          // Pretpostavljamo da nam je ruta dostupna (trebaš joj proslediti)
        line.setStartStation(startStation);  // Pretpostavljamo da nam je start stanica dostupna
        line.setEndStation(endStation);     // Pretpostavljamo da nam je krajna stanica dostupna
        line.setDepartureTime(lineDTO.getVremeKretanja());  // Postavljanje vremena kretanja
        line.setArrivalTime(lineDTO.getVremeDolaska());    // Postavljanje vremena dolaska

        return line;
    }
}