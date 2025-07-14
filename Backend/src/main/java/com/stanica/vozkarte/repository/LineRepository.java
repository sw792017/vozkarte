package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Line;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineRepository extends JpaRepository<Line, Long> {
    List<Line> findByRoute(Route route);
}
