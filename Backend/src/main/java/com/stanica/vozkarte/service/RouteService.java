package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.GetRouteDTO;
import com.stanica.vozkarte.dto.GetRouteWithTimeDTO;
import com.stanica.vozkarte.dto.RouteDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RouteService {
    void addRoute(RouteDTO routeDTO);

    Page<GetRouteDTO> getAllRoutes(Pageable pageable);

    GetRouteWithTimeDTO getRouteById(Long id);
}
