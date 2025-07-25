package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Ticket;
import com.stanica.vozkarte.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Override
    List<Ticket> findAll();
    Page<Ticket> findAllByUser(User user, Pageable pageable);
}
