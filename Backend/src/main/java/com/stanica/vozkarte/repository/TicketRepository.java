package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Override
    List<Ticket> findAll();
}
