package com.stanica.vozkarte.mapper;

import com.stanica.vozkarte.dto.RouteDTO;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Train;
import com.stanica.vozkarte.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

public class RouteMapper {

    public static RouteDTO RouteToRouteDTO(Route route) {
        if (route == null) {
            return null;
        }
        RouteDTO routeDTO = new RouteDTO();
        routeDTO.setVoz(route.getTrain().getId());  // Pretpostavljamo da je ID voza u `Train` entitetu
        routeDTO.setImeRute(route.getName());  // Ovde možete dodati ime rute iz voza (ako postoji u entitetu)
        routeDTO.setVremedatumPolaska(route.getDepartureTime().toString());  // Pretpostavljamo da je `departureTime` LocalDateTime

        // Ako želite, možete dodati listu stanica kao DTO objekti
        // Ovde ne dodajemo `stanice`, jer pretpostavljamo da neće biti u DTO-u kako ste naveli

        return routeDTO;
    }

    public static Route RouteDTOToRoute(RouteDTO routeDTO, Train train) {
        if (routeDTO == null) {
            return null;
        }
        Route route = new Route();
        Train voz = train;
        route.setName(routeDTO.getImeRute());
        route.setTrain(voz);  // Postavljanje voza u rutu
        route.setDepartureTime(LocalDateTime.parse(routeDTO.getVremedatumPolaska()));  // Pretvaranje stringa u LocalDateTime

        return route;
    }
}
