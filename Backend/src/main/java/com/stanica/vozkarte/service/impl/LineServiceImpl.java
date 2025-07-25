package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.AddLineRequestDTO;
import com.stanica.vozkarte.dto.FilterDTO;
import com.stanica.vozkarte.dto.KartaPretragaDTO;
import com.stanica.vozkarte.entity.Line;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.TicketClass;
import com.stanica.vozkarte.repository.*;
import com.stanica.vozkarte.service.LineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LineServiceImpl implements LineService {

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private TicketClassRepository ticketClassRepository;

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

    @Override
    public KartaPretragaDTO getKartaPretragaDtoFromLinijaId(Long lineId){
        Optional<Line> line = lineRepository.findById(lineId);
        return line.map(this::mapirajLinijuUDTO).orElse(null);
    }

    public KartaPretragaDTO mapirajLinijuUDTO(Line line) {
        // Dohvati sve tiket klase
        List<TicketClass> ticketClasses = ticketClassRepository.findAll();



        List<Schedule> schedules = scheduleRepository.findByRoute(line.getRoute());

        KartaPretragaDTO kartaDTO = new KartaPretragaDTO();

        // ID linije
        kartaDTO.setId(line.getId());

        kartaDTO.setRuta(line.getRoute().getId());

        // Ime voza
        kartaDTO.setIme_voza(line.getRoute().getTrain().getName());

        kartaDTO.setPocetna_stanice(line.getStartStation().getName());  // Dodato početna stanica
        kartaDTO.setKrajna_stanice(line.getEndStation().getName());     // Dodato krajnja stanica

        // Datum polaska i dolaska
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy - HH:mm");
        kartaDTO.setDatum_polaska(line.getDepartureTime().format(formatter));
        kartaDTO.setDatum_dolaska(line.getArrivalTime().format(formatter));

        // Putuje - izračunavanje razlike između departureTime i arrivalTime
        Duration duration = Duration.between(line.getDepartureTime(), line.getArrivalTime());
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        kartaDTO.setPutuje(String.format("%02d:%02d", hours, minutes));

        // Cena za 1. i 2. klasu - Računanje cene u zavisnosti od klase
        for (TicketClass ticketClass : ticketClasses) {
            if (ticketClass.getName().equals("Prva klasa")) {
                double cena1 = line.getDistance() * ticketClass.getPrice();
                kartaDTO.setCena1(25 + Math.round(cena1 / 25.0) * 25.0); // Postavljanje cene za 1. razred
            } else if (ticketClass.getName().equals("Druga klasa")) {
                double cena2 = line.getDistance() * ticketClass.getPrice();
                kartaDTO.setCena2(25 + Math.round(cena2 / 25.0) * 25.0); // Postavljanje cene za 2. razred
            }
        }

        // Rasporedi za trenutnu liniju
        int startSeq = schedules.stream()
                .filter(s -> s.getStation().getId().equals(line.getStartStation().getId()))
                .findFirst()
                .map(Schedule::getSequenceNumber)
                .orElseThrow(() -> new RuntimeException("Start station not found in schedule"));

        int endSeq = schedules.stream()
                .filter(s -> s.getStation().getId().equals(line.getEndStation().getId()))
                .findFirst()
                .map(Schedule::getSequenceNumber)
                .orElseThrow(() -> new RuntimeException("End station not found in schedule"));

        // Rasporedi koje treba proveriti – samo oni između startSeq i endSeq (ne uključuje endSeq)
        List<Schedule> relevantSchedules = schedules.stream()
                .filter(s -> {
                    int seq = s.getSequenceNumber();
                    return seq >= startSeq && seq < endSeq;
                })
                .collect(Collectors.toList());

        // Izračunaj minimalan broj slobodnih mesta
        int maxAvailableSeatsClass1 = relevantSchedules.stream()
                .mapToInt(Schedule::getAvailableSeatsClass1)
                .min()
                .orElse(0);

        int maxAvailableSeatsClass2 = relevantSchedules.stream()
                .mapToInt(Schedule::getAvailableSeatsClass2)
                .min()
                .orElse(0);

        // Prolazimo kroz rasporede i nalazimo maksimalna slobodna mesta do poslednje stanice
        for (Schedule schedule : relevantSchedules) {
            if (schedule.getStation().getId() < line.getStartStation().getId()) {
                continue; // Ignoriši rasporede pre trenutne stanice
            }

            // Na kraju linije, biramo najveći broj slobodnih mesta
            maxAvailableSeatsClass1 = Math.min(maxAvailableSeatsClass1, schedule.getAvailableSeatsClass1());
            maxAvailableSeatsClass2 = Math.min(maxAvailableSeatsClass2, schedule.getAvailableSeatsClass2());

            if (schedule.getStation().getId() == line.getEndStation().getId()) {
                break; // Prestanite kada dođemo do stanice pre poslednje
            }
        }

        // Popunjavamo DTO sa brojem slobodnih mesta
        kartaDTO.setSlobodna_mesta_1(maxAvailableSeatsClass1);
        kartaDTO.setSlobodna_mesta_2(maxAvailableSeatsClass2);

        return kartaDTO;
    }

    @Override
    public Page<KartaPretragaDTO> getFilteredKarte(FilterDTO filterDTO){
        Specification<Line> specification = LineSpecification.filterByCriteria(filterDTO);
        Pageable pageable = PageRequest.of(filterDTO.getPageNumber(), filterDTO.getPageSize());

        Page<Line> linesPage = lineRepository.findAll(specification, pageable);

        System.out.println("Pronađene linije: ");
        linesPage.getContent().forEach(line -> {
            System.out.println("ID: " + line.getId() + ", StartStation: " + line.getStartStation().getName() +
                    ", EndStation: " + line.getEndStation().getName() + ", Departure: " + line.getDepartureTime());
        });

        // Mapiraj linije u KartaPretragaDTO
        return convertListToPage(mapirajLinijeUDTO(linesPage), linesPage);
    }


    public List<KartaPretragaDTO> mapirajLinijeUDTO(Page<Line> linesPage) {
        // Dohvati sve tiket klase
        List<TicketClass> ticketClasses = ticketClassRepository.findAll();

        List<KartaPretragaDTO> kartaPretragaDTOList = new ArrayList<>();

        for (Line line : linesPage) {
            List<Schedule> schedules = scheduleRepository.findByRoute(line.getRoute());

            KartaPretragaDTO kartaDTO = new KartaPretragaDTO();

            // ID linije
            kartaDTO.setId(line.getId());

            kartaDTO.setRuta(line.getRoute().getId());

            // Ime voza
            kartaDTO.setIme_voza(line.getRoute().getTrain().getName());

            kartaDTO.setPocetna_stanice(line.getStartStation().getName());  // Dodato početna stanica
            kartaDTO.setKrajna_stanice(line.getEndStation().getName());     // Dodato krajnja stanica

            // Datum polaska i dolaska
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy - HH:mm");
            kartaDTO.setDatum_polaska(line.getDepartureTime().format(formatter));
            kartaDTO.setDatum_dolaska(line.getArrivalTime().format(formatter));

            // Putuje - izračunavanje razlike između departureTime i arrivalTime
            Duration duration = Duration.between(line.getDepartureTime(), line.getArrivalTime());
            long hours = duration.toHours();
            long minutes = duration.toMinutes() % 60;
            kartaDTO.setPutuje(String.format("%02d:%02d", hours, minutes));

            // Cena za 1. i 2. klasu - Računanje cene u zavisnosti od klase
            for (TicketClass ticketClass : ticketClasses) {
                if (ticketClass.getName().equals("Prva klasa")) {
                    double cena1 = line.getDistance() * ticketClass.getPrice();
                    kartaDTO.setCena1(25 + Math.round(cena1 / 25.0) * 25.0); // Postavljanje cene za 1. razred
                } else if (ticketClass.getName().equals("Druga klasa")) {
                    double cena2 = line.getDistance() * ticketClass.getPrice();
                    kartaDTO.setCena2(25 + Math.round(cena2 / 25.0) * 25.0); // Postavljanje cene za 2. razred
                }
            }

            // Rasporedi za trenutnu liniju
            int startSeq = schedules.stream()
                    .filter(s -> s.getStation().getId().equals(line.getStartStation().getId()))
                    .findFirst()
                    .map(Schedule::getSequenceNumber)
                    .orElseThrow(() -> new RuntimeException("Start station not found in schedule"));

            int endSeq = schedules.stream()
                    .filter(s -> s.getStation().getId().equals(line.getEndStation().getId()))
                    .findFirst()
                    .map(Schedule::getSequenceNumber)
                    .orElseThrow(() -> new RuntimeException("End station not found in schedule"));

            // Rasporedi koje treba proveriti – samo oni između startSeq i endSeq (ne uključuje endSeq)
            List<Schedule> relevantSchedules = schedules.stream()
                    .filter(s -> {
                        int seq = s.getSequenceNumber();
                        return seq >= startSeq && seq < endSeq;
                    })
                    .collect(Collectors.toList());

            // Izračunaj minimalan broj slobodnih mesta
            int maxAvailableSeatsClass1 = relevantSchedules.stream()
                    .mapToInt(Schedule::getAvailableSeatsClass1)
                    .min()
                    .orElse(0);

            int maxAvailableSeatsClass2 = relevantSchedules.stream()
                    .mapToInt(Schedule::getAvailableSeatsClass2)
                    .min()
                    .orElse(0);

            // Prolazimo kroz rasporede i nalazimo maksimalna slobodna mesta do poslednje stanice
            for (Schedule schedule : relevantSchedules) {
                if (schedule.getStation().getId() < line.getStartStation().getId()) {
                    continue; // Ignoriši rasporede pre trenutne stanice
                }

                // Na kraju linije, biramo najveći broj slobodnih mesta
                maxAvailableSeatsClass1 = Math.min(maxAvailableSeatsClass1, schedule.getAvailableSeatsClass1());
                maxAvailableSeatsClass2 = Math.min(maxAvailableSeatsClass2, schedule.getAvailableSeatsClass2());

                if (schedule.getStation().getId() == line.getEndStation().getId()) {
                    break; // Prestanite kada dođemo do stanice pre poslednje
                }
            }

            // Popunjavamo DTO sa brojem slobodnih mesta
            kartaDTO.setSlobodna_mesta_1(maxAvailableSeatsClass1);
            kartaDTO.setSlobodna_mesta_2(maxAvailableSeatsClass2);

            // Dodajemo DTO u listu
            kartaPretragaDTOList.add(kartaDTO);
        }

        return kartaPretragaDTOList;
    }

    public Page<KartaPretragaDTO> convertListToPage(List<KartaPretragaDTO> list, Page<Line> linesPage) {
        // Kreiraj Pageable objekat
        Pageable pageable = linesPage.getPageable();

        // Ukupan broj elemenata koji se slažu sa filterom
        long totalElements = linesPage.getTotalElements();

        // Kreiraj Page koristeći PageImpl, koji prima listu, pageable i ukupni broj elemenata
        return new PageImpl<>(list, pageable, totalElements);
    }


}
