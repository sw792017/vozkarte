package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KartaPretragaDTO {
    private long id;
    public Long Ruta;
    private String pocetna_stanice;
    private String krajna_stanice;
    private String ime_voza;
    private String datum_polaska;
    private String datum_dolaska;
    private String putuje;
    private double cena1;
    private double cena2;
    private int slobodna_mesta_2;
    private int slobodna_mesta_1;
}