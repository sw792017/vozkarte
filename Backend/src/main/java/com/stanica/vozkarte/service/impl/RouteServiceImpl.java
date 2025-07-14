package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.*;
import com.stanica.vozkarte.entity.*;
import com.stanica.vozkarte.exception.RouteAlreadyExistsException;
import com.stanica.vozkarte.exception.StationAlreadyExistsException;
import com.stanica.vozkarte.mapper.RouteMapper;
import com.stanica.vozkarte.repository.*;
import com.stanica.vozkarte.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RouteServiceImpl implements RouteService {

    @Value("${EARTH_RADIUS}")
    int EARTH_RADIUS;

    @Autowired
    private TrainRepository vozRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private LineRepository lineRepository;

    // Metoda koja obrađuje rutu
    @Override
    public void addRoute(RouteDTO routeDTO) {

        if (routeRepository.existsByName(routeDTO.getImeRute())) {
            throw new RouteAlreadyExistsException("Ruta sa tim imenom već postoji.");
        }

        Train voz = vozRepository.findById(routeDTO.getVoz()).orElseThrow(() -> new RuntimeException("Voz nije pronađen"));
        double brzina = voz.getSpeed(); // brzina u km/h

        List<Station> staniceIzBaze = new ArrayList<>();
        for (var rasporedDTO : routeDTO.getStanice()) {
            // Pretražujemo po ID-u stanice
            Station station = stationRepository.findById(rasporedDTO.getMesto()).orElseThrow(() -> new RuntimeException("Stanica nije pronađena"));
            staniceIzBaze.add(station);
        }

        // Iteriraj kroz stanice u ruti počevši od poslednje stanice
        for (int i = routeDTO.getStanice().size() - 1; i >= 0; i--) {
            var rasporedDTO = routeDTO.getStanice().get(i);
            Station trenutnaStanica = staniceIzBaze.get(i);

            // Ako nije poslednja stanica, izračunaj razdaljinu do sledeće stanice
            if (i < routeDTO.getStanice().size() - 1) {
                Station sledecaStanica = staniceIzBaze.get(i + 1);

                // Ako udaljenost nije uneta, izračunaj razdaljinu
                if (rasporedDTO.getUdaljenost() == 0) {
                    double udaljenost = calculateDistance(trenutnaStanica.getX(), trenutnaStanica.getY(), sledecaStanica.getX(), sledecaStanica.getY());
                    rasporedDTO.setUdaljenost(udaljenost);
                    System.out.println("Izračunata udaljenost između stanica: " + udaljenost + " km");
                }

                // Ako je vreme null, izračunaj vreme do sledeće stanice
                if (rasporedDTO.getVreme() == 0) {
                    double vreme = 60 * rasporedDTO.getUdaljenost() / brzina;
                    rasporedDTO.setVreme(vreme);
                    System.out.println("Izračunato vreme za sledeću stanicu: " + vreme + " min");
                }
            }

            // Ispis za debug
            System.out.println("Stanica: " + rasporedDTO.getMesto() + ", Udaljenost: " + rasporedDTO.getUdaljenost() + " km, Vreme " + rasporedDTO.getVreme() + " min");
        }
        createRoute(routeDTO, voz);
    }

    public RouteDTO createRoute(RouteDTO routeDTO, Train voz) {
        // Proveravamo da li postoji stanica sa istim imenom
        if (stationRepository.existsByName(routeDTO.getImeRute())) {
            throw new StationAlreadyExistsException("Ruta sa tim imenom već postoji.");
        }

        Route route = RouteMapper.RouteDTOToRoute(routeDTO, voz);
        Route savedRoute = routeRepository.save(route);

        for (int i = 0; i < routeDTO.getStanice().size(); i++) {
            var rasporedDTO = routeDTO.getStanice().get(i);
            Station station = stationRepository.findById(rasporedDTO.getMesto()).orElseThrow(() -> new RuntimeException("Stanica nije pronađena"));

            // Kreiramo novi raspored
            Schedule schedule = new Schedule();
            schedule.setRoute(savedRoute);  // Povezujemo raspored sa rutom
            schedule.setStation(station);  // Povezujemo raspored sa stanicom
            schedule.setSequenceNumber(i + 1);  // Redni broj stanice (i+1)

            // Povezivanje sa vozom
            schedule.setAvailableSeatsClass1(voz.getSeatsClass1());
            schedule.setAvailableSeatsClass2(voz.getSeatsClass2());

            // Dodeljujemo udaljenost i vreme do sledeće stanice
            schedule.setDistance(rasporedDTO.getUdaljenost());
            schedule.setTravelTimeToNextStation((int) rasporedDTO.getVreme());

            // Spremamo raspored u bazu
            scheduleRepository.save(schedule);
        }

        return RouteMapper.RouteToRouteDTO(savedRoute);
    }

    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;  // Rezultat u kilometrima
    }

    @Override
    public Page<GetRouteDTO> getAllRoutes(Pageable pageable) {
        Page<Route> routesPage = routeRepository.findAll(pageable);

        List<GetRouteDTO> routeDTOs = new ArrayList<>();
        for (Route route : routesPage.getContent()) {
            GetRouteDTO routeDTO = new GetRouteDTO();
            routeDTO.setId(route.getId());
            routeDTO.setName(route.getName());
            routeDTO.setTrainName(route.getTrain().getName());
            routeDTO.setDepartureTime(route.getDepartureTime());

            // Schedules
            List<GetScheduleDTO> GetScheduleDTOs = new ArrayList<>();
            List<Schedule> schedules = scheduleRepository.findByRoute(route);
            for (Schedule schedule : schedules) {
                GetScheduleDTO GetScheduleDTO = new GetScheduleDTO();
                GetScheduleDTO.setId(schedule.getId());
                GetScheduleDTO.setStationName(schedule.getStation().getName());
                GetScheduleDTO.setSequenceNumber(schedule.getSequenceNumber());
                GetScheduleDTO.setAvailableSeatsClass1(schedule.getAvailableSeatsClass1());
                GetScheduleDTO.setAvailableSeatsClass2(schedule.getAvailableSeatsClass2());
                GetScheduleDTO.setDistance(schedule.getDistance());
                GetScheduleDTO.setTravelTimeToNextStation(schedule.getTravelTimeToNextStation());
                GetScheduleDTOs.add(GetScheduleDTO);
            }
            routeDTO.setSchedules(GetScheduleDTOs);

            // Lines
            List<GetLineDTO> lineDTOs = new ArrayList<>();
            List<Line> lines = lineRepository.findByRoute(route);
            for (Line line : lines) {
                GetLineDTO lineDTO = new GetLineDTO();
                lineDTO.setId(line.getId());
                lineDTO.setStartStationName(line.getStartStation().getName());
                lineDTO.setEndStationName(line.getEndStation().getName());
                lineDTO.setDepartureTime(line.getDepartureTime());
                lineDTO.setArrivalTime(line.getArrivalTime());
                lineDTOs.add(lineDTO);
            }
            routeDTO.setLines(lineDTOs);

            routeDTOs.add(routeDTO);
        }

        return new PageImpl<>(routeDTOs, pageable, routesPage.getTotalElements());
    }

    @Override
    public GetRouteWithTimeDTO getRouteById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        GetRouteWithTimeDTO dto = new GetRouteWithTimeDTO();
        dto.setId(route.getId());
        dto.setName(route.getName());
        dto.setTrainName(route.getTrain().getName());
        dto.setDepartureTime(route.getDepartureTime());

        List<GetScheduleWithTimeDTO> schedules = new ArrayList<>();
        List<Schedule> scheduleList = scheduleRepository.findByRoute(route);
        LocalDateTime currentTime = route.getDepartureTime();

        for (Schedule s : scheduleList.stream()
                .sorted(Comparator.comparing(Schedule::getSequenceNumber)).toList()) {
            GetScheduleWithTimeDTO sDTO = new GetScheduleWithTimeDTO();
            sDTO.setId(s.getId());
            sDTO.setStationName(s.getStation().getName());
            sDTO.setSequenceNumber(s.getSequenceNumber());
            sDTO.setArrivalTimeAtStation(currentTime);

            currentTime = currentTime.plusMinutes((long) s.getTravelTimeToNextStation());
            schedules.add(sDTO);
        }

        dto.setSchedulesWithTimes(schedules);

        List<GetLineDTO> lines = lineRepository.findByRoute(route).stream().map(line -> {
            GetLineDTO lineDTO = new GetLineDTO();
            lineDTO.setId(line.getId());
            lineDTO.setStartStationName(line.getStartStation().getName());
            lineDTO.setEndStationName(line.getEndStation().getName());
            lineDTO.setDepartureTime(line.getDepartureTime());
            lineDTO.setArrivalTime(line.getArrivalTime());
            return lineDTO;
        }).collect(Collectors.toList());

        dto.setLines(lines);

        return dto;
    }
}
