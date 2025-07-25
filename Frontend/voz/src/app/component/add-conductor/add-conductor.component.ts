import { Component, OnInit } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { AuthService } from 'src/app/service/auth.service';

@Component({
  selector: 'app-add-conductor',
  templateUrl: './add-conductor.component.html',
  styleUrls: ['./add-conductor.component.css']
})
export class AddConductorComponent implements OnInit {

  registerForm: FormGroup;
    successMessage: string;
    router: any;
    errorMessage: string;
  
    constructor(
      private fb: FormBuilder,
      private authService: AuthService
    ) {}
  
    ngOnInit(): void {
      this.registerForm = this.fb.group({
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        dateOfBirth: ['', Validators.required],
        phone: ['', [Validators.required, Validators.pattern('^[0-9]{10,15}$')]]
      });
    }
  
    get email() {
      return this.registerForm.get('email');
    }
  
    get password() {
      return this.registerForm.get('password');
    }
  
    get firstName() {
      return this.registerForm.get('firstName');
    }
  
    get lastName() {
      return this.registerForm.get('lastName');
    }
  
    get dateOfBirth() {
      return this.registerForm.get('dateOfBirth');
    }
  
    get phone() {
      return this.registerForm.get('phone');
    }
  
    // Funkcija za popunjavanje forme sa nasumičnim podacima <!--OBRISATI ZA FINAL RELEASE-->
    fillDummyData() {
        const firstName = "Sava";
        const lastName = "Milanic";
        const email = "savo321@mail.com";
        const password = "password123";
        const dateOfBirth = "1992-01-08"; // Format: YYYY-MM-DD
        const phone = "0615448746";
  
      // Popunjava formu sa generisanim podacima
      this.registerForm.setValue({
        firstName: firstName,
        lastName: lastName,
        email: email,
        password: password,
        dateOfBirth: dateOfBirth.toString().split('T')[0], // Pretvori u ISO format
        phone: phone
      });
    }
  
    onSubmit(): void {
       if (this.registerForm.valid) {
        this.authService.registerConductor(this.registerForm.value).subscribe(
          (response) => {
            this.successMessage = 'Dodali ste novog konduktera!';  // Prikazujemo poruku o uspehu
            setTimeout(() => {
              this.router.navigate(['']);  // Preusmeravanje na početnu stranicu
            }, 2000);  // Preusmeravanje nakon 2 sekunde
          },
          (error) => {
            this.errorMessage = 'Došlo je do greške pri pravljenu konduktera.';  // Greška pri registraciji
          }
        );
      }
    }

}
