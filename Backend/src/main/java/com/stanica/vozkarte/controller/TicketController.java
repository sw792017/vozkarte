package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.*;

import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.User;
import com.stanica.vozkarte.service.LineService;
import com.stanica.vozkarte.service.TicketService;
import com.stanica.vozkarte.service.UserService;
import com.stanica.vozkarte.service.impl.StripeServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    private final LineService lineService;
    private final UserService userService;
    private final TicketService ticketService;
    private final StripeServiceImpl stripeService;

    //private TicketService  ticketService;
/*
    @GetMapping("/getAll")
    public ResponseEntity<?> getAllTickets() {
        try{
            List<TicketDTO> tickets = ticketService.getAllTickets();
            return ResponseEntity.ok(tickets);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

*/
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getKarte")
    public ResponseEntity<Page<QrDTO>> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<QrDTO> qrDTOs = ticketService.getAllQrDto(page, size);
        return ResponseEntity.ok(qrDTOs);
    }

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('CONDUCTOR')")
    @GetMapping("/getMojeKarte")
    public ResponseEntity<Page<QrDTO>> getMyTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Page<QrDTO> qrDTOs = ticketService.getMyQrDto(page, size,  request);
        return ResponseEntity.ok(qrDTOs);
    }

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('CONDUCTOR')")
    @GetMapping("/ticket/{id}")
    public ResponseEntity<TicketDTO> getTicketById(@PathVariable Long id) {
        TicketDTO dto = ticketService.getTicketById(id);
        return ResponseEntity.ok(dto);
    }

    @PreAuthorize("hasRole('CONDUCTOR')")
    @PostMapping("/verifyQr")
    public ResponseEntity<?> verifyQrCode(@RequestBody QrScanDTO dto) {
        try {
            String encryptedText = dto.getQrText();
            QrDTO ticket = ticketService.procitajQr(encryptedText);
            return ResponseEntity.ok(ticket);
        }catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/kartaFilter")
    public ResponseEntity<Page<KartaPretragaDTO>> getFilteredKarte(@RequestBody FilterDTO filterDTO) {
        // Obrađuje filterDTO koji je stigao iz frontend-a
        Page<KartaPretragaDTO> karte = lineService.getFilteredKarte(filterDTO);

        return ResponseEntity.ok(karte);  // Vraćamo listu karata u odgovoru
    }


    @PostMapping("/osnovniPodaci")//Prvi korak pri pravljenju karte
    public ResponseEntity<?> osnovniPodaci(@RequestBody TicketBasicInfoDTO ticketBasicInfoDTO) {
        try{
            KartaPretragaDTO karta = lineService.getKartaPretragaDtoFromLinijaId(ticketBasicInfoDTO.getLineId());
            Ticket ticket = ticketService.napraviSaOsnovnimPodacia(ticketBasicInfoDTO, karta, null);
            Long savedTicketId = ticketService.saveTicket(ticket);
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("ticketId", savedTicketId);
            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/osnovniPodaciUlogovan")//Prvi korak pri pravljenju karte
    public ResponseEntity<?> osnovniPodaciUlogovan(@RequestBody TicketBasicInfoDTO ticketBasicInfoDTO, HttpServletRequest request) {
        try {
            User user = userService.getMe(request);
            KartaPretragaDTO karta = lineService.getKartaPretragaDtoFromLinijaId(ticketBasicInfoDTO.getLineId());
            Ticket ticket = ticketService.napraviSaOsnovnimPodacia(ticketBasicInfoDTO, karta, user);
            Long savedTicketId = ticketService.saveTicket(ticket);
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("ticketId", savedTicketId);
            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/dodajPodatkeOKorisniku")//Drugi korak pri pravljenju karte
    public ResponseEntity<?> dodajPodatkeOKorisniku(@RequestBody DodatniPodaciDTO dodatniPodaciDTO) {
        try {
            Ticket ticket = ticketService.dodajInfomracijeKorisnika(dodatniPodaciDTO);

            ProductRequestDTO productRequest = new ProductRequestDTO();
            productRequest.setAmount((long) ticket.getPrice()); // ili kako već dohvataš cenu
            productRequest.setQuantity((long) ticket.getNumberOfPassengers());
            productRequest.setCurrency("RSD");
            productRequest.setName(ticket.getFirstName() + " " + ticket.getLastName());
            productRequest.setEmail(ticket.getEmail());
            productRequest.setTicketId(ticket.getId());
            productRequest.setTicketClass(ticket.getTicketClass().getId());

            StripeResponse stripeResponse = stripeService.chekoutProduct(productRequest);

            return ResponseEntity.ok(stripeResponse);
            /*Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("ticketId", ticket.getId());
            return ResponseEntity.ok(responseBody);*/
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionDetails(@PathVariable String sessionId) throws Exception {
        Map<String, Object> sessionDetails = stripeService.getSessionDetails(sessionId);
        Long ticketId = Long.parseLong((String) sessionDetails.get("ticketId"));
        int numberOfPassengers = Math.toIntExact((Long) sessionDetails.get("quantity"));
        Long ticketClass = Long.parseLong((String) sessionDetails.get("classId"));

        ticketService.oznaciKartuKaoKupljenu(ticketId, sessionId, numberOfPassengers, ticketClass);
        return ResponseEntity.ok(sessionDetails);
    }
/*
    // Samo za demonstraciju
    @GetMapping("/kartaPretraga")
    public List<KartaPretragaDTO> getKartaPretragaDTO() {
        // Kreiranje tri unapred definisane vrednosti za kartuPretraga
        KartaPretragaDTO karta1 = new KartaPretragaDTO();
        karta1.setId(1);
        karta1.setIme_voza("voz 651");
        karta1.setDatum_polaska("01.07.2025 - 15:55");
        karta1.setDatum_dolaska("01.07.2025 - 16:38");
        karta1.setPutuje("00:43");
        karta1.setCena(625.00);
        karta1.setSlobodna_mesta_2(161);
        karta1.setSlobodna_mesta_1(24);

        KartaPretragaDTO karta2 = new KartaPretragaDTO();
        karta2.setId(2);
        karta2.setIme_voza("voz 2411");
        karta2.setDatum_polaska("01.07.2025 - 16:15");
        karta2.setDatum_dolaska("01.07.2025 - 17:13");
        karta2.setPutuje("00:58");
        karta2.setCena(445.00);
        karta2.setSlobodna_mesta_2(181);
        karta2.setSlobodna_mesta_1(23);

        KartaPretragaDTO karta3 = new KartaPretragaDTO();
        karta3.setId(3);
        karta3.setIme_voza("voz 551");
        karta3.setDatum_polaska("01.07.2025 - 16:43");
        karta3.setDatum_dolaska("01.07.2025 - 17:19");
        karta3.setPutuje("00:36");
        karta3.setCena(661.00);
        karta3.setSlobodna_mesta_2(0);
        karta3.setSlobodna_mesta_1(0);

        System.out.println("Obrisi ovu funkciju");

        // Vraćanje svih tri karte kao listu
        return Arrays.asList(karta1, karta2, karta3);
    }
*/
}
