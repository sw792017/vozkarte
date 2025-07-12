import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { StationDTO } from 'src/app/model/station-dto';
import { VozDTO } from 'src/app/model/voz-dto';
import { RouteDTO, StanicaDTO } from 'src/app/model/route-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-napravi-rutu',
  templateUrl: './napravi-rutu.component.html',
  styleUrls: ['./napravi-rutu.component.css']
})
export class NapraviRutuComponent implements OnInit {
routeForm: FormGroup;
  vozovi: VozDTO[] = [];  // Vozovi sa tačnim tipom
  mesta: StationDTO[] = [];  // Stanice sa tačnim tipom
  mestaLoaded: boolean = false;  // Flag za praćenje učitavanja stanica
  successMessage: string = '';
  errorMessage: string = '';

  constructor(
    private fb: FormBuilder,
    private stationService: StationService
  ) {}

  ngOnInit(): void {
    this.routeForm = this.fb.group({
      imeRute: ['', Validators.required],
      voz: [null, Validators.required],
      vremedatumPolaska: [null, Validators.required],
      stanice: this.fb.array([this.createStation(), this.createStation()]) // Početno dvoje stanica
    });

    this.loadVozovi();
    this.loadMesta();
  }


  loadMesta(): void {
  this.stationService.getAllStations().subscribe({
    next: (data) => {
      this.mesta = data; // Sada nema potrebe za mapiranjem, samo postavi podatke
      console.log('Učitane stanice:', this.mesta);
      this.mestaLoaded = true;  // Oznaka da su stanice učitane
    },
    error: (err) => {
      console.error('Greška pri učitavanju stanica', err);
    }
  });
}

  loadVozovi(): void {
    this.stationService.getAllTrains().subscribe({
      next: (data: VozDTO[]) => {
        this.vozovi = data;  // Postavljamo vozove u komponentu
        console.log('Vozovi učitani:', this.vozovi);
      },
      error: (err) => {
        console.error('Greška pri učitavanju vozova', err);
      }
    });
  }

  // Getter za stanice
  get stanice() {
    return (this.routeForm.get('stanice') as FormArray);
  }

  createStation(): FormGroup {
    return this.fb.group({
      mesto: [null, Validators.required],
      udaljenost: [null], // Opciono
      vreme: [null] // Opciono
    });
  }

  addStation(): void {
    const stationGroup = this.createStation();
    this.stanice.push(stationGroup);
  }

  removeStation(index: number): void {
    if (this.stanice.length > 2) {
      this.stanice.removeAt(index);
    }
  }

  // Funkcija za slanje podataka na backend
  onSubmit(): void {
    if (this.routeForm.valid) {
      const routeData: RouteDTO = this.createRouteDTO();
      console.log('Podaci za rutnu:', routeData);
      this.stationService.addRoute(routeData).subscribe(
      response => {
        // Na uspeh - obavesti korisnika da je ruta dodata
        this.successMessage = response.message; // Poruka uspeha sa servera
        this.errorMessage = ''; // Prazni poruku greške
      },
      error => {
        // Na grešku - prikaži poruku o grešci
        console.error('Greška pri dodavanju rute:', error);
        this.successMessage = ''; // Prazni poruku uspeha
        if (error.error && error.error.message) {
          this.errorMessage = error.error.message; // Poruka greške sa servera
        } else {
          this.errorMessage = 'Greška pri dodavanju rute.';
        }
      }
    );
    }
  }

  createRouteDTO(): RouteDTO {
    const formValue = this.routeForm.value;

    // Kreiranje RouteDTO objekta
    const routeDTO: RouteDTO = {
      voz: formValue.voz,
      imeRute: formValue.imeRute,
      vremedatumPolaska: formValue.vremedatumPolaska,
      stanice: formValue.stanice.map((stanica: any) => ({
        mesto: stanica.mesto,
        udaljenost: stanica.udaljenost ? stanica.udaljenost : null, // Opcionalno
        vreme: stanica.vreme ? stanica.vreme : null,  // Opcionalno
      }))
    };

    return routeDTO;
  }
}