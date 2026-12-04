
import { ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login implements OnDestroy {

  email = '';
  password = '';

  loading = false;
  errorMessage = '';
  /** Se activa si la respuesta tarda (el plan gratuito suspende el servidor). */
  servidorIniciando = false;
  private temporizador?: ReturnType<typeof setTimeout>;

  constructor(
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  iniciarSesion(): void {

    if (this.loading) {
      return;
    }

    this.email = this.email.trim();

    if (!this.email || !this.password) {
      this.errorMessage = 'Ingresa tu correo y contraseña.';
      return;
    }

    if (!/^[^\s@]+@[^\s@]+$/.test(this.email)) {
      this.errorMessage = 'Ingresa un correo electrónico válido.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.temporizador = setTimeout(() => {
      this.servidorIniciando = true;
      this.cdr.markForCheck();
    }, 5000);

    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({
      next: () => {
        this.finalizarEspera();
        this.loading = false;
        this.router.navigate(['/inicio']);
      },
      error: (error) => {
        this.finalizarEspera();
        this.loading = false;

        if (error.status === 0) {
          this.errorMessage = 'No se pudo conectar con el servidor.';
        } else if (error.status === 401) {
          this.errorMessage = error.error?.mensaje || 'Correo o contraseña incorrectos.';
        } else {
          this.errorMessage = error.error?.mensaje || 'No se pudo iniciar sesión. Inténtalo de nuevo.';
        }

        // La aplicación funciona sin Zone.js: se avisa a Angular del cambio.
        this.cdr.markForCheck();
      }
    });
  }

  ngOnDestroy(): void {
    this.finalizarEspera();
  }

  private finalizarEspera(): void {
    clearTimeout(this.temporizador);
    this.servidorIniciando = false;
  }
}
