package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.AddLineRequestDTO;
import com.stanica.vozkarte.dto.FilterDTO;
import com.stanica.vozkarte.dto.KartaPretragaDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface LineService {
    void addLine(AddLineRequestDTO dto);

    Page<KartaPretragaDTO> getFilteredKarte(FilterDTO filterDTO);

    KartaPretragaDTO getKartaPretragaDtoFromLinijaId(Long lineId);
}
