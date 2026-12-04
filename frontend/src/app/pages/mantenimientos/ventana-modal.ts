import {
  AfterViewInit, Component, ElementRef, EventEmitter, Input, OnDestroy, Output, ViewChild
} from '@angular/core';

/** Ventana flotante basada en el elemento nativo <dialog>. */
@Component({
  selector: 'app-ventana-modal',
  standalone: true,
  template: `
    <dialog #ventana [attr.aria-label]="titulo" (cancel)="alCancelar($event)">
      <header>
        <h2>{{ titulo }}</h2>
        <p>{{ subtitulo }}</p>
      </header>
      <div class="contenido"><ng-content></ng-content></div>
      <button class="cerrar" type="button" aria-label="Cerrar" [disabled]="bloqueada" (click)="cerrar.emit()">✕</button>
    </dialog>
  `,
  styleUrl: './ventana-modal.css'
})
export class VentanaModal implements AfterViewInit, OnDestroy {

  @Input() titulo = '';
  @Input() subtitulo = '';
  /** Impide cerrar mientras se está guardando o eliminando. */
  @Input() bloqueada = false;

  @Output() cerrar = new EventEmitter<void>();

  @ViewChild('ventana') private ventana!: ElementRef<HTMLDialogElement>;

  ngAfterViewInit(): void {
    const dialogo = this.ventana.nativeElement;
    // Los entornos de prueba no implementan showModal().
    if (typeof dialogo.showModal === 'function') {
      dialogo.showModal();
    } else {
      dialogo.setAttribute('open', '');
    }
  }

  ngOnDestroy(): void {
    this.ventana?.nativeElement.close?.();
  }

  /** Tecla Escape. */
  alCancelar(evento: Event): void {
    evento.preventDefault();
    if (!this.bloqueada) {
      this.cerrar.emit();
    }
  }
}
