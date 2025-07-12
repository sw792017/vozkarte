package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
}
