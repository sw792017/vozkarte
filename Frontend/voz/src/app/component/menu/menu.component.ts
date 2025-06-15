import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/service/auth.service';
import { UserDTO } from 'src/app/model/user-dto';

@Component({
  selector: 'app-menu',
  templateUrl: './menu.component.html',
  styleUrls: ['./menu.component.css']
})
export class MenuComponent implements OnInit {
  user: UserDTO | null = null;  // Početna vrednost je null

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    // Pretplati se na Observable user$ iz AuthService
    this.authService.user$.subscribe(user => {
      this.user = user;  // Ažuriraj podatke o korisniku
    });
  }

  onLogout() {
    this.authService.logout();  // Izvrši logout
  }
}