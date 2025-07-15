package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Station;
import com.stanica.vozkarte.entity.TicketClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketClassRepository extends JpaRepository<TicketClass, Long> {
    boolean existsByName(String name);
}