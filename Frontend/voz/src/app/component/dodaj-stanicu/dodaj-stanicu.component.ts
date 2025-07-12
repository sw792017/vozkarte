import { Component, OnInit } from '@angular/core';
import { StationDTO } from 'src/app/model/station-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-dodaj-stanicu',
  templateUrl: './dodaj-stanicu.component.html',
  styleUrls: ['./dodaj-stanicu.component.css']
})
export class DodajStanicuComponent implements OnInit {

  stationData: StationDTO = {id: null, name: '', x: 0, y: 0};  // Kreiraj objekat za stanice
  errorMessage: string = '';
  successMessage: string = '';

  constructor(private stationService: StationService) { }

  ngOnInit(): void {
  }

  // Metod za slanje forme
  onSubmit(): void {
    this.stationService.addStation(this.stationData).subscribe(
      response => {
        // Na uspeh - obavesti korisnika da je stanica dodata
        this.successMessage = 'Stanica je uspešno dodata!';
        this.errorMessage = '';
        // Resetuj formu nakon uspešnog unosa
        //this.stationData = {id: null, name: '', x: 0, y: 0};//Da li treba
      },
      error => {
        // Na grešku - prikaži poruku o grešci
        console.error('Greška pri dodavanju stanice:', error);
        this.successMessage = '';
        this.errorMessage = 'Greška pri dodavanju stanice.';
      }
    );
  }

}