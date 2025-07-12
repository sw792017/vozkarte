export interface RouteDTO {
  voz: number;  // ID vozova
  imeRute: string;  // Ime rute
  vremedatumPolaska: string;  // Datum polaska u formatu stringa
  stanice: StanicaDTO[];  // Lista stanica
}

export interface StanicaDTO {
  mesto: number;  // ID stanice (mesto)
  udaljenost: number | null;  // Udaljenost do sledeće stanice (u km)
  vreme: number | null;  // Vreme do sledeće stanice (u minutima), opcionalno
}