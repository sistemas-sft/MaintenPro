import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { Login } from './login';

describe('Login', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();
  });

  it('muestra el error y libera el botón cuando las credenciales fallan', async () => {
    const fixture = TestBed.createComponent(Login);
    await fixture.whenStable();

    fixture.componentInstance.email = 'prueba@correo.test';
    fixture.componentInstance.password = 'valor-incorrecto';
    fixture.componentInstance.iniciarSesion();

    TestBed.inject(HttpTestingController)
      .expectOne(request => request.url.endsWith('/auth/login'))
      .flush({ mensaje: 'Credenciales incorrectas' }, { status: 401, statusText: 'Unauthorized' });

    // Sin detectChanges manual: reproduce el comportamiento real sin Zone.js.
    await fixture.whenStable();

    const pagina: HTMLElement = fixture.nativeElement;
    expect(pagina.textContent).toContain('Credenciales incorrectas');
    expect(pagina.querySelector('button')?.disabled).toBe(false);
  });

  it('avisa que el servidor está iniciando solo mientras la respuesta tarda', () => {
    vi.useFakeTimers();
    const fixture = TestBed.createComponent(Login);
    const componente = fixture.componentInstance;
    componente.email = 'prueba@correo.test';
    componente.password = 'valor-incorrecto';
    componente.iniciarSesion();

    vi.advanceTimersByTime(4999);
    expect(componente.servidorIniciando).toBe(false);
    vi.advanceTimersByTime(1);
    expect(componente.servidorIniciando).toBe(true);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('El servidor está iniciando');

    TestBed.inject(HttpTestingController)
      .expectOne(request => request.url.endsWith('/auth/login'))
      .flush({ mensaje: 'Credenciales incorrectas' }, { status: 401, statusText: 'Unauthorized' });

    expect(componente.servidorIniciando).toBe(false);
    vi.useRealTimers();
  });
});
