import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { LoginDTO } from '../model/login-dto';
import { UserData } from '../model/userdata';
import { catchError, tap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private userData: UserData | null = null;
  private apiUrl = 'http://localhost:8080/api/user';

  constructor(private http: HttpClient) {}

  login(loginData: LoginDTO): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/login`, loginData).pipe(
      tap(response => {
        // čuva token u sessionStorage
        sessionStorage.setItem('token', response.token);

        // čuvaj ostale podatke u aplikacijskom stanju
        const userData = {
          firstName: response.ime,
          lastName: response.prezime,
          role: response.role
        };
        sessionStorage.setItem('userData', JSON.stringify(userData));
        this.userData = userData;
      })
    );
  }

logout(): Observable<any> {
      console.log("logout poziv");

      const token = sessionStorage.getItem('token');  // Uzima jwt iz sessionStorage
      const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

      return this.http.get(`${this.apiUrl}/logout`, { headers }).pipe(
          tap((response: any) => {
              console.log(response);  // Prikazuje JSON odgovor sa servera
              sessionStorage.removeItem('token');
              sessionStorage.removeItem('userData');
              this.userData = null;
              console.log("Session obrisan nakon logout-a");
          }),
          catchError((error) => {
              console.error("Greška pri logout-u", error);
              return throwError(error);
          })
      );
  }

  register(registerData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, registerData);
  }

  registerAdmin(registerData: any): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima jwt iz sessionStorage
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.post(`${this.apiUrl}/registerAdmin`, registerData, { headers });
  }

  registerConductor(registerData: any): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima jwt iz sessionStorage
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.post(`${this.apiUrl}/registerConductor`, registerData, { headers });
  }

  // Vraća korisničke podatke koji su sačuvani u aplikaciji
  getUserData() {
    if (this.userData) {
      return this.userData;
    } else {
      const storedData = sessionStorage.getItem('userData');
      return storedData ? JSON.parse(storedData) : null;
    }
  }
}