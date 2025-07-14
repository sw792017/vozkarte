import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { VozDTO } from '../model/voz-dto';
import { Observable } from 'rxjs';
import { StationDTO } from '../model/station-dto';
import { RouteDTO } from '../model/route-dto';
import { map } from 'rxjs/operators';
import { GetRouteDto } from '../model/get-route-dto';

@Injectable({
  providedIn: 'root'
})
export class StationService {

  private apiUrl = 'http://localhost:8080/api/station';  // API putanja za station

  constructor(private http: HttpClient) { }

  // Funkcija za dodavanje novog voza
  addTrain(vozDTO: VozDTO): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima JWT iz sessionStorage

    // Dodavanje Authorization header sa Bearer tokenom
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    // Slanje POST zahteva na backend sa TrainDTO i Authorization header-om
    return this.http.post(`${this.apiUrl}/addTrain`, vozDTO, { headers });
  }

  getAllTrains(): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima JWT token iz sessionStorage
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    return this.http.get<any>(`${this.apiUrl}/getTrains`, { headers });
  }

  addStation(stationDTO: StationDTO): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima JWT iz sessionStorage

    // Dodavanje Authorization header sa Bearer tokenom
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    // Slanje POST zahteva na backend sa StationDTO i Authorization header-om
    return this.http.post(`${this.apiUrl}/addStation`, stationDTO, { headers });
  }

  getAllStations(): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima JWT token iz sessionStorage
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    return this.http.get<any>(`${this.apiUrl}/getStations`, { headers });
  }

  addRoute(routeDTO: RouteDTO): Observable<any> {
    const token = sessionStorage.getItem('token');  // Uzima JWT iz sessionStorage

    // Dodavanje Authorization header sa Bearer tokenom
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    // Slanje POST zahteva na backend sa StationDTO i Authorization header-om
    return this.http.post(`${this.apiUrl}/addRoute`, routeDTO, { headers });
  }

  // Ovaj metod konvertuje stringove u Date objekte
  getRoutes(): Observable<GetRouteDto[]> {
    const token = sessionStorage.getItem('token');
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    return this.http.get<GetRouteDto[]>(`${this.apiUrl}/getRoutes`, { headers });
  }
}
