
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { apiEndpoint } from './api-config';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  email: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly tokenKey = 'maintenpro_token';
  private readonly emailKey = 'maintenpro_email';

  constructor(private http: HttpClient) {}

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      apiEndpoint('auth/login'),
      credentials
    ).pipe(
      tap(response => {
        sessionStorage.setItem(this.tokenKey, response.token);
        sessionStorage.setItem(this.emailKey, response.email);
      })
    );
  }

  getToken(): string | null {
    return sessionStorage.getItem(this.tokenKey);
  }

  getEmail(): string {
    return sessionStorage.getItem(this.emailKey) ?? '';
  }

  /** Hay un token con formato JWT y sin expirar. La firma la valida el backend. */
  isAuthenticated(): boolean {
    const token = this.getToken();

    if (!token) {
      return false;
    }

    if (this.estaVigente(token)) {
      return true;
    }

    this.logout();
    return false;
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.emailKey);
  }

  private estaVigente(token: string): boolean {
    try {
      const partes = token.split('.');

      if (partes.length !== 3) {
        return false;
      }

      const base64 = partes[1].replace(/-/g, '+').replace(/_/g, '/');
      const relleno = '='.repeat((4 - (base64.length % 4)) % 4);
      const { exp } = JSON.parse(atob(base64 + relleno));

      return typeof exp === 'number' && exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }
}
