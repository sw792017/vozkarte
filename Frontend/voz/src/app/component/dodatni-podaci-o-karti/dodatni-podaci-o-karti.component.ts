import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { DodatniPodaciDTO } from 'src/app/model/dodatni-podaci-dto';
import { UserService } from 'src/app/service/user.service';
import { UserDTO } from 'src/app/model/user-dto';
import { KartaService } from 'src/app/service/karta.service';

@Component({
  selector: 'app-dodatni-podaci-o-karti',
  templateUrl: './dodatni-podaci-o-karti.component.html',
  styleUrls: ['./dodatni-podaci-o-karti.component.css']
})
export class DodatniPodaciOKartiComponent implements OnInit {
  userData: UserDTO | null = null;
  podaci: DodatniPodaciDTO = {
    ticketId: 0,
    firstName: '',
    lastName: '',
    birthDate: null,
    email: '',
    phone: ''
  };

  constructor(private routeA: ActivatedRoute, private http: HttpClient, private userService: UserService, private kartaService: KartaService) {}

  ngOnInit() {
    this.podaci.ticketId = Number(this.routeA.snapshot.paramMap.get('id'));
    if (sessionStorage.getItem('token')) {
      this.userService.getUserDataSafe().subscribe(
        data => {
          this.userData = data;
          console.log(this.userData)
          this.podaci.firstName = data.firstName;
          this.podaci.lastName = data.lastName;
          this.podaci.email = data.email;
          this.podaci.phone = data.phone;
          this.podaci.birthDate = data.dateOfBirth;
        },
        error => {
          console.error('Greška pri dobijanju user podataka', error);
        }
      );
    } else {
      // nije ulogovan, ne radi ništa ili prikazuješ poruku
    }
  }

  // Funkcija za slanje podataka
  submit() {
    if (
      !this.podaci.firstName?.trim() ||
      !this.podaci.lastName?.trim() ||
      !this.podaci.birthDate ||
      !this.podaci.email?.trim() ||
      !this.podaci.phone?.trim()
    ) {
      alert('Molimo popunite sva polja pre slanja.');
      return;
    }

    console.log("Podaci koji se salju\nticket_id: " + this.podaci.ticketId + "\nKorisnik: " + this.podaci.firstName + " " + this.podaci.lastName + "\nDatum: " +  this.podaci.birthDate+ "\nTelefon: " + this.podaci.phone + "\nMail: " +  this.podaci.email);
    // Pošalji na backend (zameni URL sa svojim)
    this.kartaService.dodajPodatkeOKorisniku(this.podaci).subscribe({
      next: (response) => {
        console.log("Odgovor sa servera:", response);

        if (response && response.sessionUrl) {
          window.location.href = response.sessionUrl;
        } else {
          alert('Neočekivan odgovor sa servera:\n' + JSON.stringify(response, null, 2));
        }
            },
      error: (err) => {
        alert('Greška pri slanju podataka.');
        console.error(err);
      }
    });
  }
}