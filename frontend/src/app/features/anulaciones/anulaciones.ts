import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { AnulacionDevolucion } from '../../core/models/devolucion';
import { DevolucionService } from '../../core/services/devolucion';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-anulaciones',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './anulaciones.html',
  styleUrl: './anulaciones.css',
})
export class Anulaciones implements OnInit {
  private readonly devolucionService = inject(DevolucionService);
  private readonly notificacion = inject(NotificacionService);

  readonly tamanioPagina = 10;

  anulaciones: AnulacionDevolucion[] = [];
  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroEstado = 'TODOS';
  pagina = 0;
  cargando = false;
  procesando = false;

  modalConfirmacion = false;
  seleccionada: AnulacionDevolucion | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.devolucionService
      .listarAnulaciones(this.filtroDesde, this.filtroHasta, this.filtroEstudiante, this.filtroEstado)
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (anulaciones) => {
          this.anulaciones = anulaciones;
          this.pagina = 0;
        },
        error: (error) =>
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar las devoluciones.'),
          ),
      });
  }

  get anulacionesPagina(): AnulacionDevolucion[] {
    const inicio = this.pagina * this.tamanioPagina;
    return this.anulaciones.slice(inicio, inicio + this.tamanioPagina);
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.anulaciones.length / this.tamanioPagina));
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPaginas }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginas) this.pagina = pagina;
  }

  pedirAnular(devolucion: AnulacionDevolucion): void {
    this.seleccionada = devolucion;
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
    this.seleccionada = null;
  }

  ejecutarAnulacion(): void {
    if (this.procesando || !this.seleccionada) return;
    const codigo = this.seleccionada.codd;
    this.procesando = true;
    this.devolucionService
      .anular(codigo)
      .pipe(finalize(() => (this.procesando = false)))
      .subscribe({
        next: () => {
          this.modalConfirmacion = false;
          this.seleccionada = null;
          this.notificacion.exito('Devolución anulada correctamente.');
          this.cargar();
        },
        error: (error) => {
          this.modalConfirmacion = false;
          this.notificacion.error(mensajeHttp(error, 'No se pudo anular la devolución.'));
        },
      });
  }
}
