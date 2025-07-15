package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.AddLineRequestDTO;
import com.stanica.vozkarte.entity.Line;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.repository.LineRepository;
import com.stanica.vozkarte.repository.RouteRepository;
import com.stanica.vozkarte.repository.ScheduleRepository;
import com.stanica.vozkarte.repository.StationRepository;
import com.stanica.vozkarte.service.LineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class LineServiceImpl implements LineService {

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private LineRepository lineRepository;

    @Override
    public void addLine(AddLineRequestDTO dto) {
        Route route = routeRepository.findById(dto.getRouteId())
                .orElseThrow(() -> new RuntimeException("Route not found"));

        List<Schedule> schedules = scheduleRepository.findByRoute(route);
        schedules.sort(Comparator.comparing(Schedule::getSequenceNumber));

        System.out.println("DTO startStationId: " + dto.getStartStationId());
        System.out.println("Schedules for route " + route.getId() + ":");
        for (Schedule s : schedules) {
            System.out.println("Schedule ID: " + s.getId() +
                    ", Station ID: " + s.getStation().getId() +
                    ", Station Name: " + s.getStation().getName() +
                    ", Sequence: " + s.getSequenceNumber());
        }

        Schedule startSchedule = schedules.stream()
                .filter(s -> s.getId().equals(dto.getStartStationId()))
                .findFirst().orElseThrow(() -> new RuntimeException("Start station not found"));
        System.out.println("startSchedule.getStation().getName() = " + startSchedule.getStation().getName() + " startSchedule.getSequenceNumber() = " + startSchedule.getSequenceNumber());

        Schedule endSchedule = schedules.stream()
                .filter(s -> s.getId().equals(dto.getEndStationId()))
                .findFirst().orElseThrow(() -> new RuntimeException("End station not found"));
        System.out.println("endSchedule.getStation().getName() = " + endSchedule.getStation().getName() + " endSchedule.getSequenceNumber() = " + endSchedule.getSequenceNumber());

        if (startSchedule.getSequenceNumber() > endSchedule.getSequenceNumber()) {
            throw new RuntimeException("Početna strana mora da se nalazi pre poslednje stanice");
        } else if (startSchedule.getSequenceNumber() == endSchedule.getSequenceNumber()) {
            throw new RuntimeException("Početna strana ne može da bude i poslednje stanice");
        }

        LocalDateTime departureTime = route.getDepartureTime();
        LocalDateTime startTime = departureTime;
        for (Schedule s : schedules) {
            if (s.getSequenceNumber() < startSchedule.getSequenceNumber()) {
                startTime = startTime.plusMinutes((long) s.getTravelTimeToNextStation());
            }
        }

        LocalDateTime arrivalTime = startTime;
        for (Schedule s : schedules) {
            if (s.getSequenceNumber() >= startSchedule.getSequenceNumber() &&
                    s.getSequenceNumber() < endSchedule.getSequenceNumber()) {
                arrivalTime = arrivalTime.plusMinutes((long) s.getTravelTimeToNextStation());
            }
        }

        double distance = 0;
        for (Schedule s : schedules) {
            if (s.getSequenceNumber() >= startSchedule.getSequenceNumber() &&
                    s.getSequenceNumber() < endSchedule.getSequenceNumber()) {
                distance += s.getDistance();
            }
        }

        Optional<Line> existingLine = lineRepository.findByRouteAndStartStationAndEndStation(
                route, startSchedule.getStation(), endSchedule.getStation());

        if (existingLine.isPresent()) {
            throw new RuntimeException("Linija rute sa tim mestima već postoji");
        }

        Line line = new Line();
        line.setRoute(route);
        line.setStartStation(startSchedule.getStation());
        line.setEndStation(endSchedule.getStation());
        line.setDepartureTime(startTime);
        line.setArrivalTime(arrivalTime);
        line.setDistance(distance);

        lineRepository.save(line);
    }
}
