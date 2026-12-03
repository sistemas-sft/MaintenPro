import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

function tokenDePrueba(exp: number): string {
  return `cabecera.${btoa(JSON.stringify({ exp }))}.firma`;
}

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthService);
  });

  it('acepta un token vigente', () => {
    sessionStorage.setItem('maintenpro_token', tokenDePrueba(Date.now() / 1000 + 600));
    expect(service.isAuthenticated()).toBe(true);
  });

  it('rechaza y elimina un token expirado', () => {
    sessionStorage.setItem('maintenpro_token', tokenDePrueba(Date.now() / 1000 - 10));
    expect(service.isAuthenticated()).toBe(false);
    expect(service.getToken()).toBeNull();
  });

  it('rechaza un token mal formado', () => {
    sessionStorage.setItem('maintenpro_token', 'no-es-un-jwt');
    expect(service.isAuthenticated()).toBe(false);
  });
});
