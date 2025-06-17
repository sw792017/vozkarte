import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { LoginDTO } from '../model/login-dto'; // ili gde si već smestila
import { UserDTO } from '../model/user-dto';


@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private userSubject = new BehaviorSubject<UserDTO | null>(null);
  public user$: Observable<UserDTO | null> = this.userSubject.asObservable();

  private apiUrl = 'http://localhost:8080/api/user';

  constructor(private http: HttpClient) {}

  login(loginData: LoginDTO): Observable<UserDTO> {
    return this.http.post<UserDTO>(`${this.apiUrl}/login`, loginData, { withCredentials: true });
  }

  logout(): Observable<any> {
      // Očisti podatke o korisniku i tokenu iz localStorage/sessionStorage
      sessionStorage.removeItem('role');
      sessionStorage.removeItem('userId'); // Ako koristiš token, ukloni ga iz sessionStorage

      // Očisti korisničke podatke i token u authService
      this.userSubject.next(null);  // Ovaj observable bi trebalo da prati status korisnika

      return this.http.post(`${this.apiUrl}/logout`, {}, {
        withCredentials: true
      });
  }

  setUser(user: UserDTO | null) {
    this.userSubject.next(user);
  }

  getUser() {
    return this.userSubject.value;
  }
}