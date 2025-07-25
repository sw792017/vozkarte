import { Component, ElementRef, NgModule, OnInit, ViewChild } from '@angular/core';
import { KartaService } from 'src/app/service/karta.service';
import { BrowserQRCodeReader } from '@zxing/browser';
import { Result } from '@zxing/library';
import { QrDto } from 'src/app/model/qr-dto';

@Component({
  selector: 'app-skeniraj-kartu',
  templateUrl: './skeniraj-kartu.component.html',
  styleUrls: ['./skeniraj-kartu.component.css']
})
export class SkenirajKartuComponent implements OnInit {

   @ViewChild('video', { static: true }) videoElement!: ElementRef;
  rezultat: string = '';
  greska: string = '';
  validiranaKarta: QrDto | null = null;

  private codeReader: BrowserQRCodeReader;

  constructor( private kartaService: KartaService) {
    this.codeReader = new BrowserQRCodeReader();
  }

  ngOnInit(): void {
    this.pokreniSkener();
  }

  pokreniSkener(): void {
    const codeReader = new BrowserQRCodeReader();

    codeReader.decodeFromVideoDevice(
      undefined,
      this.videoElement.nativeElement,
      (result, error, controls) => {
        if (result) {
          this.rezultat = result.getText();
          console.log("✅ QR rezultat:", this.rezultat);

          this.kartaService.posaljiQrSadrzaj(this.rezultat).subscribe({
            next: (response) => {
              if (response) {
                this.validiranaKarta = response; // objekat tipa QrDTO
                this.greska = '';
              } else {
                this.validiranaKarta = null;
                this.greska = 'Karta nije validna ili je već iskorišćena.';
              }
            },
            error: (err) => {
              console.error('❌ Backend greška:', err);
              this.validiranaKarta = null;
              this.greska = 'Greška prilikom validacije QR koda.';
            }
          });

          controls.stop(); // Zaustavi kameru nakon skeniranja
        }

        if (error && error.name !== 'NotFoundException') {
          this.greska = error.message || 'Greška pri skeniranju.';
          console.error("❌ Greška:", error);
        }
      }
    );
  }

}
