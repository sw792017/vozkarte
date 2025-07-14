import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { GetRouteWithTimeDto } from 'src/app/model/route-with-time-dto';
import { StationService } from 'src/app/service/station.service';

@Component({
  selector: 'app-pogledaj-rutu',
  templateUrl: './pogledaj-rutu.component.html',
  styleUrls: ['./pogledaj-rutu.component.css']
})
export class PogledajRutuComponent implements OnInit {

  route: GetRouteWithTimeDto | null = null;
  startStationId: number | null = null;
  endStationId: number | null = null;

  departureTime: string = '';
  arrivalTime: string = '';

  errorMessage: string = '';
  successMessage: string = '';

  constructor(private stationService: StationService, private routeA: ActivatedRoute) {}

  ngOnInit() {
    const id = Number(this.routeA.snapshot.paramMap.get('id'));
    this.stationService.getRouteById(id).subscribe(data => {
      this.route = data;
    });
  }

  updateTimes(): void {
    console.log('Start ID:', this.startStationId);
    console.log('End ID:', this.endStationId);
    console.log('Schedules:', this.route.schedulesWithTimes);

    const start = this.route.schedulesWithTimes.find(s => s.id == this.startStationId);
    const end = this.route.schedulesWithTimes.find(s => s.id == this.endStationId);

    console.log('Start:', start);
    console.log('End:', end);

    if (start && end) {
      this.departureTime = start.arrivalTimeAtStation;
      this.arrivalTime = end.arrivalTimeAtStation;
    } else {
      this.departureTime = null;
      this.arrivalTime = null;
    }
  }

  isInvalid(): boolean {
    return !this.startStationId || !this.endStationId;
  }

  addLine() {
    if (this.route && this.startStationId && this.endStationId) {
      this.stationService.addLine({
        routeId: this.route.id,
        startStationId: this.startStationId,
        endStationId: this.endStationId
      }).subscribe(
        response => {
          this.successMessage = response.message; // JSON ključ!
          this.errorMessage = '';
        },
        error => {
          console.error('Greška pri dodavanju linije:', error);
          if (error.error && error.error.error) {
            this.errorMessage = error.error.error; // Backend `Map.of("error", "...")`
          } else {
            this.errorMessage = 'Greška pri dodavanju linije.';
          }
          this.successMessage = '';
        }
      );
    }
  }

}
