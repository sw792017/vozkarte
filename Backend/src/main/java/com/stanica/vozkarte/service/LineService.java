package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.AddLineRequestDTO;
import com.stanica.vozkarte.dto.FilterDTO;
import com.stanica.vozkarte.dto.KartaPretragaDTO;

import java.util.List;

public interface LineService {
    void addLine(AddLineRequestDTO dto);

    List<KartaPretragaDTO> getFilteredKarte(FilterDTO filterDTO);
}
