package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Station;
import com.stanica.vozkarte.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByRoute(Route route);
}
