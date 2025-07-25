import { Component, OnInit } from '@angular/core';
import { VozDTO } from 'src/app/model/voz-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-pregled-vozova',
  templateUrl: './pregled-vozova.component.html',
  styleUrls: ['./pregled-vozova.component.css']
})
export class PregledVozovaComponent implements OnInit {

  constructor(private stationService: StationService) { }


  vozovi: VozDTO[] = [];
  trenutnaStranica = 0;
  ukupnoStranica = 0;

  ngOnInit() {
    this.ucitajVozove();
  }

  ucitajVozove() {
    this.stationService.getAllTrainsPage(this.trenutnaStranica, 10).subscribe({
      next: (page) => {
        this.vozovi = page.content;
        this.ukupnoStranica = page.totalPages;
        console.log(page);
      },
      error: (err) => console.error(err)
    });
  }

  sledecaStranica() {
    if (this.trenutnaStranica + 1 < this.ukupnoStranica) {
      this.trenutnaStranica++;
      this.ucitajVozove();
    }
  }

  prethodnaStranica() {
    if (this.trenutnaStranica > 0) {
      this.trenutnaStranica--;
      this.ucitajVozove();
    }
  }
}
