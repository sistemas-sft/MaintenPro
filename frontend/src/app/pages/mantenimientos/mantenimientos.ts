
import { Component, OnDestroy, OnInit, ChangeDetectorRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { apiEndpoint } from '../../core/services/api-config';
import { FormularioMantenimiento } from './formulario-mantenimiento';
import { Mantenimiento } from './mantenimiento.model';
import { VentanaModal } from './ventana-modal';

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
  imports: [CommonModule, FormsModule, FormularioMantenimiento, VentanaModal],
  templateUrl: './mantenimientos.html',
  styleUrl: './mantenimientos.css'
})
export class Mantenimientos implements OnInit, OnDestroy {

  @ViewChild('formNuevo') private formNuevo?: FormularioMantenimiento;
  private temporizadorAviso?: ReturnType<typeof setTimeout>;

  private readonly apiUrl = apiEndpoint('mantenimientos');

  mantenimientos: Mantenimiento[] = [];

  cargando = false;
  guardando = false;
  errorListado = '';
  mensaje = '';
  error = '';

  // Ventana flotante de edición
  edicion: Mantenimiento | null = null;
  guardandoEdicion = false;
  errorEdicion = '';

  // Ventana flotante de eliminación
  porEliminar: Mantenimiento | null = null;
  eliminando = false;
  errorEliminacion = '';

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

  registrarMantenimiento(): void {
    if (this.guardando) {
      return;
    }

    this.guardando = true;
    this.error = '';

    this.http.post<Mantenimiento>(this.apiUrl, this.formulario).subscribe({
      next: () => {
        this.guardando = false;
        this.limpiarFormulario();
        this.avisar('Mantenimiento registrado correctamente.');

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

  limpiarFormulario(): void {
    this.formulario = this.nuevoMantenimiento();
    this.error = '';
    this.formNuevo?.reiniciar();
  }

  editarMantenimiento(mantenimiento: Mantenimiento): void {
    // Se edita una copia: la tabla no cambia hasta guardar.
    this.edicion = { ...mantenimiento };
    this.errorEdicion = '';
    this.cerrarAviso();
  }

  cancelarEdicion(): void {
    this.edicion = null;
    this.errorEdicion = '';
  }

  guardarEdicion(): void {
    if (this.guardandoEdicion || !this.edicion?.id) {
      return;
    }

    this.guardandoEdicion = true;
    this.errorEdicion = '';

    this.http.put<Mantenimiento>(`${this.apiUrl}/${this.edicion.id}`, this.edicion).subscribe({
      next: () => {
        this.guardandoEdicion = false;
        this.cancelarEdicion();
        this.avisar('Mantenimiento actualizado correctamente.');
        // Se mantiene la página actual.
        this.listarMantenimientos();
      },
      error: (respuesta) => {
        this.guardandoEdicion = false;
        this.errorEdicion = this.mensajeError(
          respuesta, 'No se pudo guardar el mantenimiento.');
        this.cdr.markForCheck();
      }
    });
  }

  eliminarMantenimiento(mantenimiento: Mantenimiento): void {
    this.porEliminar = mantenimiento;
    this.errorEliminacion = '';
    this.cerrarAviso();
  }

  cancelarEliminacion(): void {
    this.porEliminar = null;
    this.errorEliminacion = '';
  }

  confirmarEliminacion(): void {
    const id = this.porEliminar?.id;
    if (this.eliminando || !id) {
      return;
    }

    this.eliminando = true;
    this.errorEliminacion = '';

    this.http.delete<void>(`${this.apiUrl}/${id}`).subscribe({
      next: () => {
        this.eliminando = false;
        this.cancelarEliminacion();
        this.avisar('Mantenimiento eliminado correctamente.');

        // Si se elimina el último registro de una página,
        // retroceder para evitar mostrar una página vacía.
        if (this.mantenimientos.length === 1 && this.paginaActual > 0) {
          this.paginaActual--;
        }

        this.listarMantenimientos();
      },
      error: (respuesta) => {
        this.eliminando = false;
        this.errorEliminacion = this.mensajeError(
          respuesta, 'No se pudo eliminar el mantenimiento.');
        this.cdr.markForCheck();
      }
    });
  }

  private avisar(texto: string): void {
    this.cerrarAviso();
    this.mensaje = texto;
    this.temporizadorAviso = setTimeout(() => {
      this.mensaje = '';
      this.cdr.markForCheck();
    }, 5000);
  }

  cerrarAviso(): void {
    clearTimeout(this.temporizadorAviso);
    this.mensaje = '';
  }

  ngOnDestroy(): void {
    clearTimeout(this.temporizadorAviso);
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
