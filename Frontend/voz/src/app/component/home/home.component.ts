import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FilterDTO } from 'src/app/model/filter-dto';
import { kartaPretraga } from 'src/app/model/karta-pretraga';
import { TicketBasicInfoDTO } from 'src/app/model/ticket-basic-info';
import { AuthService } from 'src/app/service/auth.service';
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
  oneWay: number = 1;
  classType: number = 2; // Razred
  numberOfPassengers: number = 1; // Broj putnika
  selectedClass: 'prva' | 'druga' = 'prva';  // Odabrana klasa (početno postavljena na 'prva')

  constructor(private kartaService: KartaService, private router: Router, private stationService:StationService) { }

  ngOnInit(): void {
    this.oneWay = 1;
    console.log('oneWay:', this.oneWay === 1 ? true : false);
    this.selectedClass = 'druga';  // Druga klasa podrazumevano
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

  getRouteColor(ruta: number): string {
    // Jednostavan heš u pastelnu boju (r,g,b od 180 do 230)
    const base = 180;
    const r = (ruta * 67) % 50 + base;
    const g = (ruta * 97) % 50 + base;
    const b = (ruta * 37) % 50 + base;
    return `rgb(${r}, ${g}, ${b})`;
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
    const body: TicketBasicInfoDTO = {
      lineId: karta.id,  // Broj voza kao ID linije
      oneWay: this.oneWay === 1 ? true : false,  // Da li je povratna karta
      ticketClass: this.selectedClass === 'prva' ? 1 : 2,  // Klasa (1 za prvu, 2 za drugu)
      numberOfPassengers: this.numberOfPassengers  // Broj putnika
    };
    console.log('Podaci za slanje:', body);
    if (this.numberOfPassengers <= 0 || this.numberOfPassengers > 5) {
      alert('Broj putnika mora biti između 1 i 5.');
      return;
    }

    if (!this.selectedClass || !this.oneWay) {
      alert('Morate uneti sve informacije.');
      return;
    }

    this.kartaService.osnovneInformacije(body).subscribe(
      response => {
        console.log('Odgovor API-ja:', response);
        // Pretpostavljam da response sadrži property 'ticketId'
        const ticketId = response.ticketId;
        console.log(`/dodatniPodaci/${ticketId}`);
        // Preusmeri na stranu za unos dodatnih podataka sa ID-jem u URL-u
        window.location.href = `/dodatniPodaci/${ticketId}`;
      },
      error => {
        console.error('Greška:', error);
        alert('Došlo je do greške prilikom kreiranja tiketa.');
      }
    );
      
    /*const body = {
      amount: karta.cena,
      quantity: 1,
      currency: 'RSD',
      name: 'Voz karta ' + karta.broj_voza
    };

    this.kartaService.kupi(body);*/
  }

}
