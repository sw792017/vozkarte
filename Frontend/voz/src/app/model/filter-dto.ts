export interface FilterDTO {
  startStationId: number | null;  // ID stanice OD
  endStationId: number | null;    // ID stanice DO
  travelDate: string;      // Datum putovanja (koristi string ili Date)
  pageNumber: number;             // Broj stranice
  pageSize: number;               // Broj elemenata po stranici
}