import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { loadStripe } from '@stripe/stripe-js';

@Injectable({
  providedIn: 'root'
})
export class KartaService {

  private apiUrl = 'http://localhost:8080/api/ticket';  // URL tvoje Spring aplikacije

  constructor(private http: HttpClient) {}

  // Pozivanje API-ja za dobijanje karata
  getAllKarte(page: number, size: number): Observable<any> {
    const params = {
      page: page.toString(),
      size: size.toString()
    };
    return this.http.get<any>(`${this.apiUrl}/kartaPretraga`);
  }

  async kupi(body: any) {
    this.http.post<any>('http://localhost:8080/api/stripe/checkout', body).subscribe({
      next: async (response) => {
        const stripe = await loadStripe('pk_test_51ReJ8uR6oXrsxTdgMYJKY8MeAEb8UUtEW3vG3qCSWCOiX4gdQH51RN5tkCoGvuxXeg64KTAJXPJihL2AsOm1niKz004EMoRGoF');

        if (response.sessionId) {
          await stripe?.redirectToCheckout({
            sessionId: response.sessionId
          });
        } else {
          console.error("Nema sessionId u odgovoru", response);
        }
      },
      error: (err) => {
        console.error("Greška u Stripe checkout pozivu:", err);
      }
    });
  }
  
}