import { Component, OnInit } from '@angular/core';
import { StationDTO } from 'src/app/model/station-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-pregled-stanica',
  templateUrl: './pregled-stanica.component.html',
  styleUrls: ['./pregled-stanica.component.css']
})
export class PregledStanicaComponent implements OnInit {

  stanice: StationDTO[] = [];
  trenutnaStranica = 0;
  brojPoStranici = 5;
  ukupnoStranica = 0;

  constructor(private stationService: StationService) {}

  ngOnInit(): void {
    this.ucitajStranicu(this.trenutnaStranica);
  }

  ucitajStranicu(stranica: number): void {
    this.stationService.getAllStationsPage(stranica, this.brojPoStranici).subscribe({
      next: (res: any) => {
        this.stanice = res.content;
        this.ukupnoStranica = res.totalPages;
        this.trenutnaStranica = stranica;
      },
      error: (err) => {
        console.error('Greška pri učitavanju stanica', err);
        this.stanice = [];
      }
    });
  }

  prethodna(): void {
    if (this.trenutnaStranica > 0) {
      this.ucitajStranicu(this.trenutnaStranica - 1);
    }
  }

  sledeca(): void {
    if (this.trenutnaStranica < this.ukupnoStranica - 1) {
      this.ucitajStranicu(this.trenutnaStranica + 1);
    }
  }

}
