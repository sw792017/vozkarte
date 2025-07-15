package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.FilterDTO;
import com.stanica.vozkarte.dto.KartaPretragaDTO;
import com.stanica.vozkarte.dto.TicketDTO;
import com.stanica.vozkarte.dto.UserDTO;

import com.stanica.vozkarte.service.LineService;
import com.stanica.vozkarte.service.TicketService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    private final LineService lineService;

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
    @PostMapping("/kartaFilter")
    public ResponseEntity<Page<KartaPretragaDTO>> getFilteredKarte(@RequestBody FilterDTO filterDTO) {
        // Obrađuje filterDTO koji je stigao iz frontend-a
        Page<KartaPretragaDTO> karte = lineService.getFilteredKarte(filterDTO);

        return ResponseEntity.ok(karte);  // Vraćamo listu karata u odgovoru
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
