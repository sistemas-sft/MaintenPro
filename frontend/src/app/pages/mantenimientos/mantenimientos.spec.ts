import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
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
});
