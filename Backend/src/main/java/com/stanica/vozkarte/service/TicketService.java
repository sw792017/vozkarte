package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.DodatniPodaciDTO;
import com.stanica.vozkarte.dto.KartaPretragaDTO;
import com.stanica.vozkarte.dto.TicketBasicInfoDTO;
import com.stanica.vozkarte.dto.TicketDTO;
import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.TicketClass;
import com.stanica.vozkarte.entity.User;

import java.util.List;

public interface TicketService {

    List<TicketDTO> getAllTickets();

    Ticket napraviSaOsnovnimPodacia(TicketBasicInfoDTO ticketBasicInfoDTO, KartaPretragaDTO karta, User user);

    Ticket dodajInfomracijeKorisnika(DodatniPodaciDTO dodatniPodaciDTO);

    Long saveTicket(Ticket ticket);

    void oznaciKartuKaoKupljenu(Long ticketId, String sessionId, int quantity, Long ticketClassId);
}
