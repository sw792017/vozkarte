import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FilterDTO } from 'src/app/model/filter-dto';
import { kartaPretraga } from 'src/app/model/karta-pretraga';
import { KartaService } from 'src/app/service/karta.service';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  karte: kartaPretraga[] = [];  // Ovdje čuvamo karte
  currentPage: number = 0;  // Trenutna stranica
  totalPages: number = 0;   // Ukupan broj stranica
  pageSize: number = 10;    // Broj karata po stranici
  totalKarte: number = 0;   // Ukupan broj karata

  stations: any[] = []; // Lista stanica
  startStationId: number | null = null; // Trenutno selektovana stanica OD
  endStationId: number | null = null; // Trenutno selektovana stanica DO
  travelDate: string | null = null; // Datum putovanja
  oneWay: boolean = true; // Da li je jedan smer
  returnTrip: boolean = false; // Da li je povratno putovanje
  classType: number = 2; // Razred
  numberOfPassengers: number = 1; // Broj putnika
  selectedClass: 'prva' | 'druga' = 'prva';  // Odabrana klasa (početno postavljena na 'prva')

  constructor(private kartaService: KartaService, private router: Router, private stationService:StationService) { }

  ngOnInit(): void {
    this.loadStations();
  }

  loadStations(): void {
    this.stationService.getAllStations().subscribe(
      (response) => {
        this.stations = response;  // Postavljamo stanice iz backend odgovora
        console.log('Podaci o stanicama:', this.stations);  // Proveri podatke u konzoli
      },
      (error) => {
        console.error('Greška pri učitavanju stanica', error);  // Logovanje greške ako nešto pođe po zlu
      }
    );
  }

  // Kreiranje FilterDTO objekta i slanje na backend
  searchTickets(): void {
  const filterDTO: FilterDTO = {
    startStationId: this.startStationId,
    endStationId: this.endStationId,
    travelDate: this.travelDate,
    pageNumber: this.currentPage,
    pageSize: this.pageSize
  };

  console.log("FilterDTO pre slanja:", filterDTO);

  this.kartaService.getFilteredKarte(filterDTO).subscribe(
    (response) => {
      console.log('Pretraga karata:', response);  // Loguj ceo odgovor sa servera

      if (response && response.content && Array.isArray(response.content)) {
        this.karte = response.content;  // Niz sa kartama
        this.totalPages = response.totalPages; // Ukupan broj stranica
        this.totalKarte = response.totalElements; // Ukupan broj karata
      } else {
        console.error('Nema karata u odgovoru');
        this.karte = []; // Ako nije niz ili je prazan, dodeljujemo prazan niz
      }
    },
    (error) => {
      console.error('Greška pri pretrazi karata', error);
      this.karte = [];  // Ako dođe do greške
    }
  );
}

  onClassChange(selectedClass: string): void {
    this.selectedClass = selectedClass === 'prva' ? 'prva' : 'druga';
  }
  
  // Navigacija na sledeću stranicu
  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.searchTickets();  // Ponovo pozivamo pretragu sa novom stranom
    }
  }

  // Navigacija na prethodnu stranicu
  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.searchTickets();  // Ponovo pozivamo pretragu sa novom stranom
    }
  }

  checkout(karta: any): void {
    const body = {
      amount: karta.cena,
      quantity: 1,
      currency: 'RSD',
      name: 'Voz karta ' + karta.broj_voza
    };

    this.kartaService.kupi(body);
}

}
