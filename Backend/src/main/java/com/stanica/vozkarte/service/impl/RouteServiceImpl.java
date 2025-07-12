package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.RouteDTO;
import com.stanica.vozkarte.dto.StationDTO;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Station;
import com.stanica.vozkarte.entity.Train;
import com.stanica.vozkarte.exception.RouteAlreadyExistsException;
import com.stanica.vozkarte.exception.StationAlreadyExistsException;
import com.stanica.vozkarte.exception.TrainAlreadyExistsException;
import com.stanica.vozkarte.mapper.StationMapper;
import com.stanica.vozkarte.mapper.RouteMapper;
import com.stanica.vozkarte.repository.RouteRepository;
import com.stanica.vozkarte.repository.ScheduleRepository;
import com.stanica.vozkarte.repository.StationRepository;
import com.stanica.vozkarte.repository.TrainRepository;
import com.stanica.vozkarte.service.RouteService;
import com.stanica.vozkarte.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
}
