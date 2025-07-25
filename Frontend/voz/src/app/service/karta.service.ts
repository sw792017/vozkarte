import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { loadStripe } from '@stripe/stripe-js';
import { FilterDTO } from '../model/filter-dto';
import { TicketBasicInfoDTO } from '../model/ticket-basic-info';
import { DodatniPodaciDTO } from '../model/dodatni-podaci-dto';
import { kartaDto } from '../model/karta-dto';
import { QrDto } from '../model/qr-dto';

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
    return this.http.get<any>(`${this.apiUrl}/kartaFilter`);
  }

  posaljiQrSadrzaj(qrText: string): Observable<any> {
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.post(`${this.apiUrl}/verifyQr`, { qrText }, { headers });
  }

  getKartePregled(page: number, size: number) {
    const params = {
      page: page.toString(),
      size: size.toString()
    };
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.get<any>(`${this.apiUrl}/getKarte`, { params, headers });
  }

  getMojeKartePregled(page: number, size: number) {
    const params = {
      page: page.toString(),
      size: size.toString()
    };
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.get<any>(`${this.apiUrl}/getMojeKarte`, { params, headers });
  }

  getTicketById(ticketId: number) {
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    console.log(`${this.apiUrl}/getKarta/${ticketId}`);
    return this.http.get<kartaDto>(`${this.apiUrl}/ticket/${ticketId}`, { headers });
  }

  getFilteredKarte(filterDTO: FilterDTO): Observable<any> {
    // Postavljanje zaglavlja (ako je potrebno, trenutno nije potrebno za JWT)
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    // Slanje POST zahteva sa filterDTO podacima kao telom
    return this.http.post<any>(`${this.apiUrl}/kartaFilter`, filterDTO, { headers: headers });
  }

  osnovneInformacije(ticketBasicInfoDTO: TicketBasicInfoDTO) {
    console.log(sessionStorage.getItem('token'));
    if(sessionStorage.getItem('token')){
      console.log("Ulogovan pzoiv");
      const token = sessionStorage.getItem('token');
      const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
      return this.http.post<any>(`${this.apiUrl}/osnovniPodaciUlogovan`, ticketBasicInfoDTO, { headers });
    }else{
      console.log("Izlogovan pzoiv");
      return this.http.post<any>(`${this.apiUrl}/osnovniPodaci`, ticketBasicInfoDTO);
    }
  }

  dodajPodatkeOKorisniku(podaci: DodatniPodaciDTO): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/dodajPodatkeOKorisniku`, podaci);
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