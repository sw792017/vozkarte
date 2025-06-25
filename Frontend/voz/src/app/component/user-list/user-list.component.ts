import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { UserService } from 'src/app/service/user.service';

@Component({
  selector: 'app-user-list',
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.css']
})
export class UserListComponent implements OnInit {
  users: any[] = [];  // Ovdje čuvamo korisnike
  currentPage: number = 0;  // Trenutna stranica
  totalPages: number = 0;   // Ukupan broj stranica
  pageSize: number = 10;    // Broj korisnika po stranici
  totalUsers: number = 0;   // Ukupan broj korisnika

  constructor(private userService: UserService, private router: Router) {}

  ngOnInit(): void {
    this.loadUsers(this.currentPage);  // Učitaj korisnike na početnoj stranici
  }

  loadUsers(page: number): void {
    this.userService.getAllUsers(page, this.pageSize).subscribe({
      next: (data) => {
        this.users = data.content;  // Prikazivanje korisnika za trenutnu stranicu
        this.totalPages = data.totalPages;  // Ukupan broj stranica
        this.totalUsers = data.totalElements;  // Ukupan broj korisnika
      },
      error: (err) => {
        console.error('Greška pri učitavanju korisnika', err);
      }
    });
  }

  // Navigacija na sledeću stranicu
  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadUsers(this.currentPage);
    }
  }

  // Navigacija na prethodnu stranicu
  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadUsers(this.currentPage);
    }
  }

  // Navigacija do stranice profila korisnika
  viewUserProfile(userId: number): void {
    this.router.navigate([`/user-profile/${userId}`]);  // Navigacija sa korisničkim ID-om
  }
}