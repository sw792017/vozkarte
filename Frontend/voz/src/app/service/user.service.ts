import { Injectable } from '@angular/core';

import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserDTO } from '../model/user-dto';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private apiUrl = 'http://localhost:8080/api/user';

  constructor(private http: HttpClient) {}

  getUserData(): Observable<UserDTO> {
    const token = sessionStorage.getItem('token');
    //console.log(token);
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    //console.log(headers);
    // Slanje GET zahteva sa Authorization headerom
    return this.http.get<UserDTO>(`${this.apiUrl}/getMe`, { headers });
  }

  getUserDataSafe(): Observable<UserDTO> {
    const token = sessionStorage.getItem('token');
    //console.log(token);
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    //console.log(headers);
    // Slanje GET zahteva sa Authorization headerom
    return this.http.get<UserDTO>(`${this.apiUrl}/getMeSafe`, { headers });
  }

  getUserDataById(userId: number): Observable<UserDTO> {
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.get<UserDTO>(`${this.apiUrl}/${userId}`, { headers });
  }

   getAllUsers(page: number, size: number): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima jwt iz sessionStorage
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    // Poziv API-ja za korisnike sa parametrima za paginaciju
    return this.http.get<any>(`${this.apiUrl}/users?page=${page}&size=${size}`, { headers });
  }

  updateUserData(user: UserDTO): Observable<any> {
    const token = sessionStorage.getItem('token');
    if (!token) {
      throw new Error('Token is missing!');
    }
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    
    return this.http.post(`${this.apiUrl}/updateMe`, user, { headers });  // promeni da bude PUT metoda
  }
}