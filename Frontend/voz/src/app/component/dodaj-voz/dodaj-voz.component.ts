import { Component, OnInit } from '@angular/core';
import { VozDTO } from 'src/app/model/voz-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-dodaj-voz',
  templateUrl: './dodaj-voz.component.html',
  styleUrls: ['./dodaj-voz.component.css']
})
export class DodajVozComponent implements OnInit {

  trainData: VozDTO = {id:null, name: '', seatsClass1: 0, seatsClass2: 0, speed: 0 };
  errorMessage: string = '';
  successMessage: string = '';

  constructor(private stationService: StationService) { }

  ngOnInit(): void {
  }

  onSubmit(): void {
    this.stationService.addTrain(this.trainData).subscribe(
      response => {
        // Na uspeh - obavesti korisnika da je voz dodat
        this.successMessage = 'Voz je uspešno dodat!';
        this.errorMessage = '';
      },
      error => {
        // Na grešku - prikaži poruku o grešci
        console.error('Greška pri dodavanju voza:', error);
        this.successMessage = '';
        this.errorMessage = 'Greška pri dodavanju voza.';
      }
    );
  }

}
