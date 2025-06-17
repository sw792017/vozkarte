import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { environment } from 'src/environments/environment';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  sessionData: any = null;  // Čuvanje podataka sa servera
  errorMessage: string = '';  // Greška ako nešto ne ide kako treba

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
  }

   debugSession() {
    this.http.get(`${environment.apiUrl}/user/debug-session`, { withCredentials: true }).subscribe({
      next: (data) => {
        this.sessionData = data;  // Čuvanje podataka iz odgovora
        console.log('Sesija podaci:', data);
      },
      error: (err) => {
        this.errorMessage = 'Došlo je do greške pri učitavanju sesije.';
        console.error('Greška:', err);
      }
    });
  }

}
