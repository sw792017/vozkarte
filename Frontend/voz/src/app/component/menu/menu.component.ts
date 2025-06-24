import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/service/auth.service';
import { UserData } from 'src/app/model/userdata';

@Component({
  selector: 'app-menu',
  templateUrl: './menu.component.html',
  styleUrls: ['./menu.component.css']
})
export class MenuComponent implements OnInit {
  user: UserData | null = null;  // Početna vrednost je null

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    // Pretplati se na Observable user$ iz AuthService
     this.user = this.authService.getUserData();  // Ovdje koristimo novu metodu getUserData()

    // Ako korisnik nije logovan, možemo pozvati API da proverimo da li je potrebno autentifikovati
    // Ovo je opcionalno, zavisno od tvoje aplikacije
    if (!this.user) {
      console.log("Nema podataka o korisniku. Možda treba da se ponovo prijavi.");
    }
  }

  onLogout(): void {
  console.log("Logout funkcija");
  this.authService.logout().subscribe({
    next: () => {
      // Kada logout uspe, obriši korisničke podatke i osveži meni
      console.log("Uspesan logout, podaci obrisani");
      this.user = null;  // Očisti korisničke podatke u frontendu
    },
    error: (error) => {
      console.error('Greška pri logout-u', error);  // Ispis greške u slučaju problema sa logout-om
    }
  });
}
}