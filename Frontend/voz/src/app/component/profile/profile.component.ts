import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { UserDTO } from '../../model/user-dto';
import { UserService } from 'src/app/service/user.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  user: UserDTO | null = null;

  constructor(private route: ActivatedRoute, private userService: UserService) {}

  ngOnInit(): void {
    this.userService.getMe().subscribe({
      next: data => this.user = data,
      error: err => console.error('Greška pri učitavanju korisnika:', err)
    });
  }

  onSubmit() {
  if (!this.user) return;

  this.userService.update(this.user).subscribe({
    next: updated => {
      this.user = updated;
      alert('Profil je uspešno ažuriran.');
    },
    error: err => {
      console.error('Greška pri ažuriranju profila:', err);
      alert('Došlo je do greške pri čuvanju.');
    }
  });
}
}