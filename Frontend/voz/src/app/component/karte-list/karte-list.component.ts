import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { QrDto } from 'src/app/model/qr-dto';
import { KartaService } from 'src/app/service/karta.service';

@Component({
  selector: 'app-karte-list',
  templateUrl: './karte-list.component.html',
  styleUrls: ['./karte-list.component.css']
})
export class KarteListComponent implements OnInit {

  tickets: QrDto[] = [];  // Ovdje čuvamo karte
  currentPage: number = 0;  // Trenutna stranica
  totalPages: number = 0;   // Ukupan broj stranica
  pageSize: number = 10;    // Broj karata po stranici
  totalTickets: number = 0;   // Ukupan broj karata

  constructor(private kartaService: KartaService, private router: Router) {}

  ngOnInit(): void {
    this.loadTickets(this.currentPage);  // Učitaj karte na početnoj stranici
  }

  loadTickets(page: number): void {
    this.kartaService.getKartePregled(page, this.pageSize).subscribe({
      next: (data) => {
        this.tickets = data.content.map(ticket => ({   
          ...ticket,
          departureTime: new Date(ticket.departureTime * 1000)
        }));
        console.log(this.tickets);
        this.totalPages = data.totalPages;  // Ukupan broj stranica
        this.totalTickets = data.totalElements;  // Ukupan broj karata
      },
      error: (err) => {
        console.error('Greška pri učitavanju karata', err);
      }
    });
  }

  // Navigacija na sledeću stranicu
  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadTickets(this.currentPage);
    }
  }

  // Navigacija na prethodnu stranicu
  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadTickets(this.currentPage);
    }
  }

  // Navigacija do stranice sa detaljima o karti
  viewTicketDetails(ticketId: number): void {
    console.log(ticketId);
    this.router.navigate([`/pogledajKartu/${ticketId}`]);  // Navigacija sa ID-om karte
  }

}
