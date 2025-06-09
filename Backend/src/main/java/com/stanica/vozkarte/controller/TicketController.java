package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.TicketDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.service.TicketService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    private TicketService  ticketService;

    @GetMapping("/getAll")
    public ResponseEntity<?> getAllTickets() {
        try{
            List<TicketDTO> tickets = ticketService.getAllTickets();
            return ResponseEntity.ok(tickets);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
