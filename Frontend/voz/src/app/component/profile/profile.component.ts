import { Component, OnInit } from '@angular/core';
import { UserService } from 'src/app/service/user.service';
import { UserDTO } from 'src/app/model/user-dto';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  user: UserDTO | null = null; // Ovdje ćeš držati podatke korisnika
  isEditMode: boolean = false;
  successMessage: string = '';  // Poruka o uspehu
  errorMessage: string = '';    // Poruka o grešci

  constructor(private userService: UserService) { }

  ngOnInit(): void {
    this.userService.getUserData().subscribe({
      next: (data) => {
        this.user = data; // Popuni podatke u komponentu
        console.log(this.user); // Loguj korisničke podatke
      },
      error: (err) => {
        console.error('Greška pri učitavanju podataka', err); // Prikazivanje greške ako dođe do problema
      }
    });
  }

  toggleEditMode() {
    this.isEditMode = !this.isEditMode;  // Prebacivanje između prikaza i editovanja
    //this.successMessage = ''; // Reset poruke o uspehu
    //this.errorMessage = '';   // Reset poruke o grešci
  }

  onSubmit() {
    // Proslijediti podatke na backend za čuvanje (ako je potrebno)
    if (this.user && this.user.firstName && this.user.lastName && this.user.phone) {
      this.userService.updateUserData(this.user).subscribe(response => {
        console.log('Data updated successfully');
        this.successMessage = 'Podaci su uspešno ažurirani!';
        this.toggleEditMode();  // Isključivanje edit mode-a nakon uspešnog slanja
      }, error => {
        console.error('Error updating data', error);
        this.errorMessage = 'Došlo je do greške prilikom ažuriranja podataka. Pokušajte ponovo.';
      });
    }
  }
}