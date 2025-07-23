package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.*;
import com.stanica.vozkarte.entity.*;
import com.stanica.vozkarte.repository.*;
import com.stanica.vozkarte.service.RouteService;
import com.stanica.vozkarte.service.TicketService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TicketServiceImpl implements TicketService {
    private RouteRepository routeRepository;
    private TicketRepository ticketRepository;
    private TicketClassRepository ticketClassRepository;
    private LineRepository lineRepository;
    private ScheduleRepository scheduleRepository;

    @Override
    public Ticket napraviSaOsnovnimPodacia(TicketBasicInfoDTO ticketBasicInfoDTO, KartaPretragaDTO karta, User user) {
        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setPurchaseTime(LocalDateTime.now());//za slucaj da odustane od kupovine, nepotpune karte se brisu ako su starije od 1h

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy - HH:mm");
        ticket.setDepartureTime(LocalDateTime.parse(karta.getDatum_polaska(), formatter));
        ticket.setArrivalTime(LocalDateTime.parse(karta.getDatum_dolaska(), formatter));
        ticket.setStartStation(karta.getPocetna_stanice());
        ticket.setEndStation(karta.getKrajna_stanice());
        ticket.setNumberOfPassengers(ticketBasicInfoDTO.getNumberOfPassengers());
        ticket.setReturnTicket(!ticketBasicInfoDTO.isOneWay());
        ticket.setStatus(TicketStatus.PROCESSING);

        Optional<Line> foundLine = lineRepository.findById(ticketBasicInfoDTO.getLineId());
        ticket.setLine(foundLine.orElseThrow(() -> new RuntimeException("Linija nije pronađena")));

        if(ticketBasicInfoDTO.getTicketClass() == 1)//cena za prvu klasu
            ticket.setPrice(karta.getCena1()*ticketBasicInfoDTO.getNumberOfPassengers());
        else{//cena za drugu klasu
            ticket.setPrice(karta.getCena2()*ticketBasicInfoDTO.getNumberOfPassengers());
        }

        Optional<TicketClass> ticketClass = ticketClassRepository.findById(ticketBasicInfoDTO.getTicketClass());
        ticket.setTicketClass(ticketClass.orElseThrow(() -> new RuntimeException("Klasa tiketa nije pronađena")));

        return ticket;
    }

    @Override
    public Ticket dodajInfomracijeKorisnika(DodatniPodaciDTO dodatniPodaciDTO) {

        Ticket ticket = ticketRepository.findById(dodatniPodaciDTO.getTicketId()).orElseThrow(() -> new RuntimeException("Karta nije pronađena"));

        ticket.setEmail(dodatniPodaciDTO.getEmail());
        ticket.setFirstName(dodatniPodaciDTO.getFirstName());
        ticket.setLastName(dodatniPodaciDTO.getLastName());
        ticket.setPhone(dodatniPodaciDTO.getPhone());
        ticket.setBirthDate(dodatniPodaciDTO.getBirthDate().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate());

        ticketRepository.save(ticket);

        return ticket;
    }

    @Override
    public Long saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket).getId();
    }

    @Override
    public void oznaciKartuKaoKupljenu(Long ticketId, String sessionId, int quantity, Long ticketClassId) {
        Ticket ticket = ticketRepository.findById((Long) ticketId).orElseThrow(() -> new RuntimeException("Karta nije pronađena"));

        ticket.setStatus(TicketStatus.ACTIVE);
        ticket.setStripePaymentIntentId(sessionId);

        TicketClass ticketClass = ticketClassRepository.findById(ticketClassId).orElseThrow(() -> new RuntimeException("Klasa nije pronađena"));
        updateBrSlobodnihMesta(ticket, quantity, ticketClass);
        ticketRepository.save(ticket);
    }

    private void updateBrSlobodnihMesta(Ticket ticket, int quantity, TicketClass ticketClass) {
        Long routeId = ticket.getLine().getRoute().getId();
        Route route = routeRepository.findById(routeId).orElseThrow(() -> new RuntimeException("Ruta nije pronađena"));;

        Long startId = ticket.getLine().getStartStation().getId();
        Long endId = ticket.getLine().getEndStation().getId();

        // Pronađi seqNumber za start i end
        int startSeq = -1;
        int endSeq = -1;

        List<Schedule> rasporedi = scheduleRepository.findByRoute(route);
        for (Schedule s : rasporedi) {
            if (s.getStation().getId().equals(startId)) {
                startSeq = s.getSequenceNumber();
            } else if (s.getStation().getId().equals(endId)) {
                endSeq = s.getSequenceNumber();
            }
        }

        // Ako nije pronađeno, baci grešku
        if (startSeq == -1 || endSeq == -1) {
            throw new RuntimeException("Start ili end stanica nije pronađena u rasporedu.");
        }


        int finalStartSeq = startSeq;
        int finalEndSeq = endSeq;
        List<Schedule> staniceIzmedju = rasporedi.stream()
                .filter(s -> s.getSequenceNumber() >= finalStartSeq && s.getSequenceNumber() < finalEndSeq)
                .sorted(Comparator.comparingInt(Schedule::getSequenceNumber)) // ako želiš redosled
                .collect(Collectors.toList());

        for (Schedule s : staniceIzmedju) {
            System.out.println(s.getId() + ") " + s.getStation().getName() + " Putnima " + quantity + " Klasa " + ticketClass.getClass().getName() );

            if(ticketClass.getId() == 1)
                s.setAvailableSeatsClass1(s.getAvailableSeatsClass1() - quantity);
            else
                s.setAvailableSeatsClass2(s.getAvailableSeatsClass2() - quantity);

            scheduleRepository.save(s);
        }

        return;
    }


    @Override
    public List<TicketDTO> getAllTickets() {
        List<Ticket> tickets = ticketRepository.findAll();
        return null;//tickets.stream().map(TicketMapper::ticketToTicketDto).collect(Collectors.toList());
    }
}
