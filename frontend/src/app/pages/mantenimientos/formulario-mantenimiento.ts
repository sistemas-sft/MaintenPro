import { Component, EventEmitter, Input, Output, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { Mantenimiento } from './mantenimiento.model';

/** Campos de un mantenimiento. Se usa para registrar y para editar. */
@Component({
  selector: 'app-formulario-mantenimiento',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './formulario-mantenimiento.html',
  styleUrl: './formulario-mantenimiento.css'
})
export class FormularioMantenimiento {

  @Input({ required: true }) modelo!: Mantenimiento;
  /** Evita identificadores repetidos cuando hay dos formularios en pantalla. */
  @Input() prefijo = '';
  @Input() textoEnvio = 'Guardar';
  @Input() textoSecundario = 'Cancelar';
  @Input() guardando = false;

  @Output() enviar = new EventEmitter<void>();
  @Output() secundario = new EventEmitter<void>();

  @ViewChild('formulario') private formRef?: NgForm;

  /** El formulario vacío no debe mostrar errores de la captura anterior. */
  reiniciar(): void {
    this.formRef?.form.markAsUntouched();
    this.formRef?.form.markAsPristine();
  }
}
