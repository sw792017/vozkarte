package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.GetRouteDTO;
import com.stanica.vozkarte.dto.RouteDTO;
import com.stanica.vozkarte.dto.StationDTO;
import com.stanica.vozkarte.dto.TrainDTO;
import com.stanica.vozkarte.exception.RouteAlreadyExistsException;
import com.stanica.vozkarte.exception.StationAlreadyExistsException;
import com.stanica.vozkarte.exception.TrainAlreadyExistsException;
import com.stanica.vozkarte.service.RouteService;
import com.stanica.vozkarte.service.StationService;
import com.stanica.vozkarte.service.TrainService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/api/station")
public class StationController {

    private TrainService trainService;
    private StationService stationService;
    private RouteService routeService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addTrain")
    public ResponseEntity<?> createTrain(@RequestBody TrainDTO trainDTO) {
        try {
            // Pozivamo servis da dodamo novi Train u bazu
            TrainDTO savedTrain = trainService.createTrain(trainDTO);

            // Vraćamo odgovor sa statusom 201 (Created) i detaljima novog Train objekta
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTrain);
        }catch (TrainAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addStation")
    public ResponseEntity<?> createStation(@RequestBody StationDTO stationDTO) {
        try {
            // Pozivamo servis da dodamo novi Station u bazu
            StationDTO savedStation = stationService.createStation(stationDTO);

            // Vraćamo odgovor sa statusom 201 (Created) i detaljima novog Train objekta
            return ResponseEntity.status(HttpStatus.CREATED).body(savedStation);
        }catch (StationAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getStations")
    public ResponseEntity<?> getAllStations() {
        List<StationDTO> stations = stationService.getAllStations();

        if (stations.isEmpty()) {
            // Ako nema stanica, vraćamo No Content (204)
            return new ResponseEntity<>("No stations found", HttpStatus.NO_CONTENT);
        }

        // Vraćamo listu stanica sa statusom OK (200)
        return new ResponseEntity<>(stations, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getTrains")
    public ResponseEntity<?> getAllTrains() {
        List<TrainDTO> trains = trainService.getAllTrains();

        if (trains.isEmpty()) {
            // Ako nema stanica, vraćamo No Content (204)
            return new ResponseEntity<>("No trains found", HttpStatus.NO_CONTENT);
        }

        // Vraćamo listu stanica sa statusom OK (200)
        return new ResponseEntity<>(trains, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addRoute")
    public ResponseEntity<Map<String, String>> addRoute(@RequestBody RouteDTO routeDTO) {
        try {
            // Pozivamo servis da dodamo novi Station u bazu
            routeService.addRoute(routeDTO);

            // Vraćamo odgovor sa statusom 201 (Created)
            Map<String, String> response = new HashMap<>();
            response.put("message", "Ruta uspešno dodata");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (RouteAlreadyExistsException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Ruta sa tim imenom vec postoji");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getRoutes")
    public List<GetRouteDTO> getRoutes() {
        return routeService.getAllRoutes();
    }

}
