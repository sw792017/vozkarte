import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-success',
  templateUrl: './success.component.html',
  styleUrls: ['./success.component.css']
})
export class SuccessComponent implements OnInit {

  sessionId: string | null = null;
  productName: string | null = null;
  amount: number | null = null;
  currency: string | null = null;
  loading = true;
  error: string | null = null;

  constructor(private route: ActivatedRoute, private http: HttpClient) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.sessionId = params['session_id'] || null;

      if (this.sessionId) {
        // Pozovi backend da dobiješ detalje sesije
        this.http.get<any>(`http://localhost:8080/api/stripe/session/${this.sessionId}`).subscribe({
          next: data => {
            this.productName = data.name;
            this.amount = data.amount_total / 100; // Stripe amount je u centima
            this.currency = data.currency.toUpperCase();
            this.loading = false;
          },
          error: err => {
            this.error = 'Ne mogu da dohvatim detalje sesije.';
            this.loading = false;
          }
        });
      } else {
        this.error = 'Nema session ID u URL-u.';
        this.loading = false;
      }
    });
  }

}