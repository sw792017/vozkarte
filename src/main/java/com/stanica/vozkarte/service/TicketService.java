package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.TicketDTO;

import java.util.List;

public interface TicketService {

    List<TicketDTO> getAllTickets();
}
