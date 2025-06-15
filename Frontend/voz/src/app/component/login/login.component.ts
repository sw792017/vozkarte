import { Component } from '@angular/core';
import { AuthService } from '../../service/auth.service';
import { LoginDTO } from '../../model/login-dto';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email: string = '';
  password: string = '';
  errorMessage: string = '';

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit() {
    const loginData: LoginDTO = {
      email: this.email,
      password: this.password
    };

    this.authService.login(loginData).subscribe({
      next: user => {
        console.log('Korisnik:', user);
        this.authService.setUser(user);
      },
      error: err => {
        console.error('Login error:', err);
      }
    });
  }
}