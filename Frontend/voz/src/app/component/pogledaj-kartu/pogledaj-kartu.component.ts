import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { kartaDto } from 'src/app/model/karta-dto';
import { KartaService } from 'src/app/service/karta.service';

@Component({
  selector: 'app-pogledaj-kartu',
  templateUrl: './pogledaj-kartu.component.html',
  styleUrls: ['./pogledaj-kartu.component.css']
})
export class PogledajKartuComponent implements OnInit {
  ticket: any = {};
  qrCodeImage: string = '';

  constructor(private route: ActivatedRoute, private kartaService: KartaService) {}

  ngOnInit(): void {
    const ticketId = this.route.snapshot.params['id'];
    this.loadTicketDetails(ticketId);
  }

  loadTicketDetails(ticketId: number): void {
    this.kartaService.getTicketById(ticketId).subscribe({
        next: (data: kartaDto) => {
          this.ticket = data;
          this.qrCodeImage = `data:image/png;base64,${this.ticket.qrCode}`;
        },
        error: (err) => {
          console.error('Greška pri učitavanju detalja o karti', err);
        }
      });
    }
  }
