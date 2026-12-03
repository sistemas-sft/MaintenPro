
import { Component, OnInit, ChangeDetectorRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { apiEndpoint } from '../../core/services/api-config';

interface Mantenimiento {
  id?: number;
  equipo: string;
  tipoMantenimiento: string;
  descripcion: string;
  fecha: string;
  responsable: string;
  estado: string;
}

interface RespuestaPaginada {
  content: Mantenimiento[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  numberOfElements: number;
  empty: boolean;
}

@Component({
  selector: 'app-mantenimientos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mantenimientos.html',
  styleUrl: './mantenimientos.css'
})
export class Mantenimientos implements OnInit {

  @ViewChild('formMantenimiento') private formRef?: NgForm;

  private readonly apiUrl = apiEndpoint('mantenimientos');

  mantenimientos: Mantenimiento[] = [];

  cargando = false;
  guardando = false;
  errorListado = '';
  mensaje = '';
  error = '';
  modoEdicion = false;

  // Configuración de paginación
  paginaActual = 0;
  tamanioPagina = 5;
  totalRegistros = 0;
  totalPaginas = 0;

  tamaniosPagina = [5, 10, 20, 50];

  formulario: Mantenimiento = this.nuevoMantenimiento();

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.listarMantenimientos();
  }

  nuevoMantenimiento(): Mantenimiento {
    return {
      equipo: '',
      tipoMantenimiento: 'Preventivo',
      descripcion: '',
      fecha: this.fechaLocal(),
      responsable: '',
      estado: 'Pendiente'
    };
  }

  private fechaLocal(fecha = new Date()): string {
    const mes = String(fecha.getMonth() + 1).padStart(2, '0');
    const dia = String(fecha.getDate()).padStart(2, '0');
    return `${fecha.getFullYear()}-${mes}-${dia}`;
  }

  listarMantenimientos(): void {
    this.cargando = true;
    this.errorListado = '';
    this.cdr.detectChanges();

    const parametros = {
      page: this.paginaActual.toString(),
      size: this.tamanioPagina.toString(),
      sortBy: 'id',
      direction: 'desc'
    };

    this.http.get<RespuestaPaginada>(
      this.apiUrl,
      { params: parametros }
    ).subscribe({
      next: (respuesta) => {
        this.mantenimientos = respuesta.content;
        this.totalRegistros = respuesta.totalElements;
        this.totalPaginas = respuesta.totalPages;

        this.cargando = false;
        this.cdr.detectChanges();
      },
      error: (respuesta) => {
        this.cargando = false;
        this.mantenimientos = [];
        this.errorListado = this.mensajeError(
          respuesta, 'No se pudieron cargar los mantenimientos.');

        this.cdr.detectChanges();
      }
    });
  }

  cambiarPagina(pagina: number): void {
    if (
      pagina < 0 ||
      pagina >= this.totalPaginas ||
      pagina === this.paginaActual
    ) {
      return;
    }

    this.paginaActual = pagina;
    this.listarMantenimientos();
  }

  cambiarTamanioPagina(): void {
    this.paginaActual = 0;
    this.listarMantenimientos();
  }

  private mensajeError(respuesta: HttpErrorResponse, porDefecto: string): string {
    if (respuesta.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }
    return respuesta.error?.mensaje || porDefecto;
  }

  guardarMantenimiento(): void {
    if (this.guardando) {
      return;
    }

    this.guardando = true;
    this.mensaje = '';
    this.error = '';

    const solicitud =
      this.modoEdicion && this.formulario.id
        ? this.http.put<Mantenimiento>(
            `${this.apiUrl}/${this.formulario.id}`,
            this.formulario
          )
        : this.http.post<Mantenimiento>(
            this.apiUrl,
            this.formulario
          );

    solicitud.subscribe({
      next: () => {
        this.guardando = false;
        this.mensaje = this.modoEdicion
          ? 'Mantenimiento actualizado correctamente.'
          : 'Mantenimiento registrado correctamente.';

        this.cancelarEdicion();

        // Volver a la primera página para visualizar
        // el registro más reciente.
        this.paginaActual = 0;
        this.listarMantenimientos();
      },
      error: (respuesta) => {
        this.guardando = false;
        this.error = this.mensajeError(
          respuesta, 'No se pudo guardar el mantenimiento.');
        this.cdr.markForCheck();
      }
    });
  }

  editarMantenimiento(mantenimiento: Mantenimiento): void {
    this.formulario = { ...mantenimiento };
    this.modoEdicion = true;
    this.mensaje = '';
    this.error = '';
    document.getElementById('mantenimientos')?.scrollIntoView?.({ behavior: 'smooth' });
  }

  eliminarMantenimiento(mantenimiento: Mantenimiento): void {
    if (!mantenimiento.id) {
      this.error = 'No se encontró el ID del mantenimiento.';
      return;
    }

    if (!confirm(
      `¿Deseas eliminar el mantenimiento del equipo ${mantenimiento.equipo}?`
    )) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    this.http.delete<void>(
      `${this.apiUrl}/${mantenimiento.id}`
    ).subscribe({
      next: () => {
        this.mensaje = 'Mantenimiento eliminado correctamente.';

        // Si se elimina el último registro de una página,
        // retroceder para evitar mostrar una página vacía.
        if (
          this.mantenimientos.length === 1 &&
          this.paginaActual > 0
        ) {
          this.paginaActual--;
        }

        // Si se estaba editando el registro eliminado, limpiar el formulario.
        if (this.formulario.id === mantenimiento.id) {
          this.cancelarEdicion();
        }

        this.listarMantenimientos();
      },
      error: (respuesta) => {
        this.error = this.mensajeError(
          respuesta, 'No se pudo eliminar el mantenimiento.');
        this.cdr.markForCheck();
      }
    });
  }

  cancelarEdicion(): void {
    this.formulario = this.nuevoMantenimiento();
    this.modoEdicion = false;
    // El formulario vacío no debe mostrar errores de la captura anterior.
    this.formRef?.form.markAsUntouched();
    this.formRef?.form.markAsPristine();
  }

  get pendientes(): number {
    return this.mantenimientos.filter(
      m => m.estado === 'Pendiente'
    ).length;
  }

  get completados(): number {
    return this.mantenimientos.filter(
      m => m.estado === 'Completado'
    ).length;
  }

  get primerRegistro(): number {
    return this.totalRegistros === 0
      ? 0
      : this.paginaActual * this.tamanioPagina + 1;
  }

  get ultimoRegistro(): number {
    return Math.min(
      (this.paginaActual + 1) * this.tamanioPagina,
      this.totalRegistros
    );
  }
}
