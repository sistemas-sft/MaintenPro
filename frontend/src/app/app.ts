
import { Component } from '@angular/core';
import {
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet
} from '@angular/router';

import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterLink,
    RouterLinkActive,
    RouterOutlet
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  constructor(
    public router: Router,
    private authService: AuthService
  ) {}

  get correo(): string {
    return this.authService.getEmail();
  }

  get iniciales(): string {
    return this.correo.slice(0, 2).toUpperCase() || 'MP';
  }

  esLogin(): boolean {
    return this.router.url.startsWith('/login');
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}