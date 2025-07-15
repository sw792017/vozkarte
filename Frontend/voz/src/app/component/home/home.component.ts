import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { KartaService } from 'src/app/service/karta.service';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  karte: any[] = [];  // Ovdje čuvamo karte
  currentPage: number = 0;  // Trenutna stranica
  totalPages: number = 0;   // Ukupan broj stranica
  pageSize: number = 10;    // Broj karata po stranici
  totalKarte: number = 0;   // Ukupan broj karata

  stations: any[] = []; // Lista stanica
  stanicaod: number | null = null; // Trenutno selektovana stanica OD
  stanicado: number | null = null; // Trenutno selektovana stanica DO

  constructor(private kartaService: KartaService, private router: Router, private stationService:StationService) { }

  ngOnInit(): void {
    this.loadKarte(this.currentPage);  // Učitaj karte na početnoj stranici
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

  loadKarte(page: number): void {
    this.kartaService.getAllKarte(page, this.pageSize).subscribe({
      next: (data) => {
        this.karte = data;  // Podaci su sada direktno lista karata
        console.log('Podaci o kartama:', this.karte);  // Proveri podatke u konzoli
      },
      error: (err) => {
        console.error('Greška pri učitavanju karata', err);
      }
    });
  }
// Navigacija na sledeću stranicu
  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadKarte(this.currentPage);
    }
  }

  // Navigacija na prethodnu stranicu
  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadKarte(this.currentPage);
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
