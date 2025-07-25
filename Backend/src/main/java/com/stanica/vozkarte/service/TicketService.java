package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.*;
import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.TicketClass;
import com.stanica.vozkarte.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TicketService {

    Ticket napraviSaOsnovnimPodacia(TicketBasicInfoDTO ticketBasicInfoDTO, KartaPretragaDTO karta, User user);

    Ticket dodajInfomracijeKorisnika(DodatniPodaciDTO dodatniPodaciDTO);

    Long saveTicket(Ticket ticket);

    void oznaciKartuKaoKupljenu(Long ticketId, String sessionId, int quantity, Long ticketClassId) throws Exception;

    QrDTO procitajQr(String encryptedData) throws Exception;

    Page<QrDTO> getAllQrDto(int page, int size);

    @Transactional(readOnly = true)
    Page<QrDTO> getMyQrDto(int page, int size, HttpServletRequest request);

    TicketDTO getTicketById(Long id);
}
