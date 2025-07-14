import { Component, OnInit } from '@angular/core';
import { GetRouteDto } from 'src/app/model/get-route-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-route-list',
  templateUrl: './route-list.component.html',
  styleUrls: ['./route-list.component.css']
})
export class RouteListComponent implements OnInit {

  routes: GetRouteDto[] = [];

  constructor(private stationService: StationService) {}

  ngOnInit(): void {
    this.loadRoutes();
  }

  loadRoutes(): void {
    this.stationService.getRoutes().subscribe({
      next: (data) => this.routes = data,
      error: (err) => console.error('Greška prilikom učitavanja ruta:', err)
    });
  }

}
