package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Route;
import com.stanica.vozkarte.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long>{
    boolean existsByName(String name);
}
