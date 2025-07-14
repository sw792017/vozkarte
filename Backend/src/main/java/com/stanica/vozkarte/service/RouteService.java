package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.GetRouteDTO;
import com.stanica.vozkarte.dto.RouteDTO;

import java.util.List;

public interface RouteService {
    void addRoute(RouteDTO routeDTO);

    List<GetRouteDTO> getAllRoutes();
}
