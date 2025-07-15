package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Line;
import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Schedule;
import com.stanica.vozkarte.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LineRepository extends JpaRepository<Line, Long>, JpaSpecificationExecutor<Line> {
    List<Line> findByRoute(Route route);

    Optional<Line> findByRouteAndStartStationAndEndStation(Route route, Station startStation, Station endStation);
}
