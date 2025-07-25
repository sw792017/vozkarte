import { Component } from '@angular/core';
import { AuthService } from '../../service/auth.service';
import { LoginDTO } from '../../model/login-dto';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email: string = '';
  password: string = '';
  errorMessage: string = '';

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit() {
    const loginData: LoginDTO = {
      email: this.email,
      password: this.password
    };

    this.authService.login(loginData).subscribe({
      next: response => {
        // Sačuvaj podatke u aplikaciji, možeš dobiti podatke direktno iz response
        console.log('Korisnik logovan:', response);

        // Provera da li je login uspešan i preusmeravanje na početnu stranu
        if (this.authService.getUserData()) {
          this.router.navigate(['/']);  // Ili neka druga ruta
        }
      },
      error: err => {
        this.errorMessage = 'Pogrešan email ili lozinka';
        console.error('Login error:', err);
      }
    });
  }

  // Funkcija za popunjavanje korisničkih podataka <!--OBRISATI ZA FINAL RELEASE-->
  fillUserData(): void {
    (document.getElementById('email') as HTMLInputElement).value = 'pera.peric@example.com';  // Korisnički email
    (document.getElementById('password') as HTMLInputElement).value = 'lozinka123';        // Korisnička lozinka
  }

  // Funkcija za popunjavanje admin podataka <!--OBRISATI ZA FINAL RELEASE-->
  fillAdminData(): void {
    (document.getElementById('email') as HTMLInputElement).value = 'peraperic@example.com';     // Admin email
    (document.getElementById('password') as HTMLInputElement).value = 'lozinka123';           // Admin lozinka
  }
  fillConductorData(): void {
    (document.getElementById('email') as HTMLInputElement).value = 'kondukter@example.com';     // Admin email
    (document.getElementById('password') as HTMLInputElement).value = 'lozinka123';           // Admin lozinka
  }
}