import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import {
  AnulacionDevolucion,
  Devolucion as DevolucionModelo,
  PrestamoDevolucion,
} from '../../core/models/devolucion';
import { DevolucionService } from '../../core/services/devolucion';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

type TabDevolucion = 'prestamos' | 'devoluciones' | 'anulaciones';

@Component({
  selector: 'app-devolucion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './devolucion.html',
  styleUrl: './devolucion.css',
})
export class Devolucion implements OnInit {
  private readonly devolucionService = inject(DevolucionService);
  private readonly notificacion = inject(NotificacionService);

  tab: TabDevolucion = 'prestamos';
  readonly tamanioPagina = 10;

  prestamos: PrestamoDevolucion[] = [];
  devoluciones: DevolucionModelo[] = [];
  anulaciones: AnulacionDevolucion[] = [];

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroCodinv: number | null = null;
  filtroCodp: number | null = null;
  filtroEstadoAnulacion = 'TODOS';
  filtroSituacionPrestamo = 'PRESTADOS';

  paginaPrestamos = 0;
  paginaDevoluciones = 0;
  paginaAnulaciones = 0;

  cargando = false;
  procesando = false;

  modalDevolucion = false;
  modalConfirmacion = false;
  prestamoSeleccionado: PrestamoDevolucion | null = null;
  devolucionSeleccionada: DevolucionModelo | null = null;
  anulacionSeleccionada: AnulacionDevolucion | null = null;
  fechaDevolucion = this.fechaISO(new Date());
  codigosSeleccionados: number[] = [];
  accionPendiente: 'devolver' | 'anular' = 'devolver';

  ngOnInit(): void {
    this.cargarPrestamos();
  }

  cambiarTab(tab: TabDevolucion): void {
    this.tab = tab;
    if (tab === 'prestamos') this.cargarPrestamos();
    if (tab === 'devoluciones') this.cargarDevoluciones();
    if (tab === 'anulaciones') this.cargarAnulaciones();
  }

  cargarPrestamos(): void {
    this.cargando = true;
    this.devolucionService
      .listarPrestamos({
        desde: this.filtroDesde,
        hasta: this.filtroHasta,
        estudiante: this.filtroEstudiante,
        codinv: this.filtroCodinv,
        situacion: this.filtroSituacionPrestamo,
      })
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (prestamos) => {
          this.prestamos = prestamos;
          this.paginaPrestamos = 0;
        },
        error: (error) =>
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los préstamos pendientes.'),
          ),
      });
  }

  cargarDevoluciones(): void {
    this.cargando = true;
    this.devolucionService
      .listarDevoluciones(this.filtroCodp)
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (devoluciones) => {
          this.devoluciones = devoluciones;
          this.paginaDevoluciones = 0;
        },
        error: (error) =>
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar las devoluciones.'),
          ),
      });
  }

  cargarAnulaciones(): void {
    this.cargando = true;
    this.devolucionService
      .listarAnulaciones(
        this.filtroDesde,
        this.filtroHasta,
        this.filtroEstudiante,
        this.filtroEstadoAnulacion,
      )
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (anulaciones) => {
          this.anulaciones = anulaciones;
          this.paginaAnulaciones = 0;
        },
        error: (error) =>
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar las anulaciones.'),
          ),
      });
  }

  get prestamosPagina(): PrestamoDevolucion[] {
    return this.paginar(this.prestamos, this.paginaPrestamos);
  }

  get devolucionesPagina(): DevolucionModelo[] {
    return this.paginar(this.devoluciones, this.paginaDevoluciones);
  }

  get anulacionesPagina(): AnulacionDevolucion[] {
    return this.paginar(this.anulaciones, this.paginaAnulaciones);
  }

  get totalPaginasPrestamos(): number {
    return Math.max(1, Math.ceil(this.prestamos.length / this.tamanioPagina));
  }

  get totalPaginasDevoluciones(): number {
    return Math.max(1, Math.ceil(this.devoluciones.length / this.tamanioPagina));
  }

  get totalPaginasAnulaciones(): number {
    return Math.max(1, Math.ceil(this.anulaciones.length / this.tamanioPagina));
  }

  get paginasPrestamos(): number[] {
    return Array.from({ length: this.totalPaginasPrestamos }, (_, indice) => indice);
  }

  get paginasDevoluciones(): number[] {
    return Array.from({ length: this.totalPaginasDevoluciones }, (_, indice) => indice);
  }

  get paginasAnulaciones(): number[] {
    return Array.from({ length: this.totalPaginasAnulaciones }, (_, indice) => indice);
  }

  cambiarPaginaPrestamos(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasPrestamos) this.paginaPrestamos = pagina;
  }

  cambiarPaginaDevoluciones(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasDevoluciones) this.paginaDevoluciones = pagina;
  }

  cambiarPaginaAnulaciones(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasAnulaciones) this.paginaAnulaciones = pagina;
  }

  abrirDevolucion(prestamo: PrestamoDevolucion): void {
    this.prestamoSeleccionado = prestamo;
    this.fechaDevolucion = this.fechaISO(new Date());
    this.codigosSeleccionados = prestamo.detalles
      .filter((detalle) => detalle.estado === 1)
      .map((detalle) => detalle.codinv);
    this.modalDevolucion = true;
  }

  cerrarDevolucion(): void {
    if (this.procesando) return;
    this.modalDevolucion = false;
    this.prestamoSeleccionado = null;
    this.codigosSeleccionados = [];
  }

  toggleCodigo(codinv: number, event: Event): void {
    const marcado = (event.target as HTMLInputElement).checked;
    if (marcado) {
      if (!this.codigosSeleccionados.includes(codinv)) this.codigosSeleccionados.push(codinv);
    } else {
      this.codigosSeleccionados = this.codigosSeleccionados.filter((item) => item !== codinv);
    }
  }

  guardarDevolucion(): void {
    if (!this.prestamoSeleccionado) return;
    if (!this.fechaDevolucion) {
      this.notificacion.error('Seleccione la fecha de devolución.');
      return;
    }
    if (this.codigosSeleccionados.length === 0) {
      this.notificacion.error('Seleccione al menos un ejemplar a devolver.');
      return;
    }
    this.accionPendiente = 'devolver';
    this.modalConfirmacion = true;
  }

  pedirAnularDevolucion(devolucion: DevolucionModelo): void {
    this.devolucionSeleccionada = devolucion;
    this.anulacionSeleccionada = null;
    this.accionPendiente = 'anular';
    this.modalConfirmacion = true;
  }

  pedirAnularAnulacion(anulacion: AnulacionDevolucion): void {
    this.anulacionSeleccionada = anulacion;
    this.devolucionSeleccionada = null;
    this.accionPendiente = 'anular';
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
  }

  ejecutarConfirmacion(): void {
    if (this.procesando) return;
    this.procesando = true;

    if (this.accionPendiente === 'devolver') {
      if (!this.prestamoSeleccionado) {
        this.procesando = false;
        return;
      }
      this.devolucionService
        .guardar({
          codp: this.prestamoSeleccionado.codp,
          fecha: this.fechaDevolucion,
          codigosInventario: this.codigosSeleccionados,
        })
        .pipe(finalize(() => (this.procesando = false)))
        .subscribe({
          next: () => {
            this.modalConfirmacion = false;
            this.modalDevolucion = false;
            this.notificacion.exito('Devolución registrada correctamente.');
            this.cargarPrestamos();
          },
          error: (error) => {
            this.modalConfirmacion = false;
            this.notificacion.error(mensajeHttp(error, 'No se pudo registrar la devolución.'));
          },
        });
      return;
    }

    const codigo = this.devolucionSeleccionada?.codd ?? this.anulacionSeleccionada?.codd;
    if (!codigo) {
      this.procesando = false;
      return;
    }
    this.devolucionService
      .anular(codigo)
      .pipe(finalize(() => (this.procesando = false)))
      .subscribe({
        next: () => {
          this.modalConfirmacion = false;
          this.notificacion.exito('Devolución anulada correctamente.');
          if (this.tab === 'devoluciones') this.cargarDevoluciones();
          if (this.tab === 'anulaciones') this.cargarAnulaciones();
          this.cargarPrestamos();
        },
        error: (error) => {
          this.modalConfirmacion = false;
          this.notificacion.error(mensajeHttp(error, 'No se pudo anular la devolución.'));
        },
      });
  }

  private paginar<T>(lista: T[], pagina: number): T[] {
    const inicio = pagina * this.tamanioPagina;
    return lista.slice(inicio, inicio + this.tamanioPagina);
  }

  private fechaISO(fecha: Date): string {
    return fecha.toISOString().slice(0, 10);
  }
}
