package com.stanica.vozkarte.dto;

public class KartaPretragaDTO {
    private long id;
    private int broj_voza;
    private String datum_polaska;
    private String datum_dolaska;
    private String putuje;
    private double cena;
    private int slobodna_mesta_2;
    private int slobodna_mesta_1;

    // Getteri i Setteri
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getBroj_voza() {
        return broj_voza;
    }

    public void setBroj_voza(int broj_voza) {
        this.broj_voza = broj_voza;
    }

    public String getDatum_polaska() {
        return datum_polaska;
    }

    public void setDatum_polaska(String datum_polaska) {
        this.datum_polaska = datum_polaska;
    }

    public String getDatum_dolaska() {
        return datum_dolaska;
    }

    public void setDatum_dolaska(String datum_dolaska) {
        this.datum_dolaska = datum_dolaska;
    }

    public String getPutuje() {
        return putuje;
    }

    public void setPutuje(String putuje) {
        this.putuje = putuje;
    }

    public double getCena() {
        return cena;
    }

    public void setCena(double cena) {
        this.cena = cena;
    }

    public int getSlobodna_mesta_2() {
        return slobodna_mesta_2;
    }

    public void setSlobodna_mesta_2(int slobodna_mesta_2) {
        this.slobodna_mesta_2 = slobodna_mesta_2;
    }

    public int getSlobodna_mesta_1() {
        return slobodna_mesta_1;
    }

    public void setSlobodna_mesta_1(int slobodna_mesta_1) {
        this.slobodna_mesta_1 = slobodna_mesta_1;
    }
}