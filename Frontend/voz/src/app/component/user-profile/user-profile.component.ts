import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { UserDTO } from 'src/app/model/user-dto';
import { UserService } from 'src/app/service/user.service';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.css']
})
export class UserProfileComponent implements OnInit {
  user: UserDTO | null = null;

  constructor(
    private userService: UserService,
    private route: ActivatedRoute  // Korišćenje ActivatedRoute za uzimanje ID-a iz URL-a
  ) {}

  ngOnInit(): void {
    const userId = this.route.snapshot.paramMap.get('id');  // Uzimanje ID-a iz URL-a
    if (userId) {
      this.loadUserProfile(+userId);  // Učitavanje podataka o korisniku
    }
  }

  loadUserProfile(userId: number): void {
    this.userService.getUserDataById(userId).subscribe({
      next: (data) => {
        this.user = data;  // Čuvanje podataka korisnika u user objekt
      },
      error: (err) => {
        console.error('Greška pri učitavanju profila korisnika', err);
      }
    });
  }
}