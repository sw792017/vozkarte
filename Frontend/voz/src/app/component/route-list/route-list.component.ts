import { Component, OnInit } from '@angular/core';
import { GetRouteDto } from 'src/app/model/get-route-dto';
import { StationService } from 'src/app/service/station.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-route-list',
  templateUrl: './route-list.component.html',
  styleUrls: ['./route-list.component.css']
})
export class RouteListComponent implements OnInit {

  routes: GetRouteDto[] = [];
  totalElements = 0;
  totalPages = 0;
  currentPage = 0;
  pageSize = 5;

  constructor(private stationService: StationService, private router: Router) {}

  ngOnInit(): void {
    this.loadRoutes();
  }

  loadRoutes(): void {
    this.stationService.getRoutes(this.currentPage, this.pageSize).subscribe({
      next: (page) => {
        this.routes = page.content;
        this.totalElements = page.totalElements;
        this.totalPages = page.totalPages;
        this.currentPage = page.number;
      },
      error: (err) => console.error(err)
    });
  }

  nextPage(): void {
    if (this.currentPage + 1 < this.totalPages) {
      this.currentPage++;
      this.loadRoutes();
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadRoutes();
    }
  }

  goToRoute(id: number) {
    this.router.navigate(['/ruta', id]);
  }

}
