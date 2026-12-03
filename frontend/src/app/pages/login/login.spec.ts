import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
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
});
