import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { afterEach, vi } from 'vitest';
import { Mantenimientos } from './mantenimientos';

describe('Mantenimientos', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Mantenimientos],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();
  });

  afterEach(() => vi.useRealTimers());

  // Los dos extremos del día: con fecha UTC fallaría al oeste o al este de Greenwich.
  it.each([
    ['al final del día', new Date(2026, 11, 3, 23, 30)],
    ['al inicio del día', new Date(2026, 11, 3, 0, 30)]
  ])('propone la fecha local %s', (_caso, ahora) => {
    vi.useFakeTimers();
    vi.setSystemTime(ahora);

    const componente = TestBed.createComponent(Mantenimientos).componentInstance;

    expect(componente.formulario.fecha).toBe('2026-12-03');
  });

  const registro = {
    id: 7, equipo: 'Bomba', tipoMantenimiento: 'Preventivo', descripcion: 'Revisión general',
    fecha: '2026-12-01', responsable: 'Ana', estado: 'Pendiente'
  };
  const url = (peticion: { url: string }) => peticion.url.endsWith('/mantenimientos/7');

  it('edita en una ventana flotante sin tocar el formulario de registro', () => {
    const fixture = TestBed.createComponent(Mantenimientos);
    const componente = fixture.componentInstance;
    const http = TestBed.inject(HttpTestingController);

    componente.editarMantenimiento(registro);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('dialog')).not.toBeNull();
    expect(componente.formulario.equipo).toBe('');

    componente.edicion!.estado = 'Completado';
    expect(registro.estado).toBe('Pendiente');
    componente.guardarEdicion();

    const peticion = http.expectOne(url);
    expect(peticion.request.method).toBe('PUT');
    expect(peticion.request.body.estado).toBe('Completado');
    peticion.flush(peticion.request.body);

    expect(componente.edicion).toBeNull();
    expect(componente.mensaje).toContain('actualizado');
    componente.ngOnDestroy();
  });

  it('solo elimina después de confirmar en la ventana', () => {
    const fixture = TestBed.createComponent(Mantenimientos);
    const componente = fixture.componentInstance;
    const http = TestBed.inject(HttpTestingController);

    componente.eliminarMantenimiento(registro);
    http.expectNone(url);
    componente.cancelarEliminacion();
    componente.confirmarEliminacion();
    http.expectNone(url);

    componente.eliminarMantenimiento(registro);
    componente.confirmarEliminacion();

    const peticion = http.expectOne(url);
    expect(peticion.request.method).toBe('DELETE');
    peticion.flush(null);

    expect(componente.porEliminar).toBeNull();
    componente.ngOnDestroy();
  });
});
