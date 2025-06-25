import { Component, OnInit } from '@angular/core';

import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { AuthService } from 'src/app/service/auth.service';


@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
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
      const firstName = "Marko";
      const lastName = "Savic";
      const email = "marko.savic@mail.com";
      const password = "password123";
      const dateOfBirth = "1990-05-06"; // Format: YYYY-MM-DD
      const phone = "0601234567";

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
      this.authService.register(this.registerForm.value).subscribe(
        (response) => {
          this.successMessage = 'Registracija je uspela!';  // Prikazujemo poruku o uspehu
          setTimeout(() => {
            this.router.navigate(['']);  // Preusmeravanje na početnu stranicu
          }, 2000);  // Preusmeravanje nakon 2 sekunde
        },
        (error) => {
          this.errorMessage = 'Došlo je do greške pri registraciji.';  // Greška pri registraciji
        }
      );
    }
  }
}