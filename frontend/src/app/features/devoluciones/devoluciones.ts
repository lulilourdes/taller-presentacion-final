import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { Devolucion as DevolucionModelo, PrestamoDevolucion } from '../../core/models/devolucion';
import { DevolucionService } from '../../core/services/devolucion';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-devoluciones',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './devoluciones.html',
  styleUrl: './devoluciones.css',
})
export class Devoluciones implements OnInit {
  private readonly devolucionService = inject(DevolucionService);
  private readonly notificacion = inject(NotificacionService);

  readonly tamanioPagina = 10;

  prestamos: PrestamoDevolucion[] = [];
  devoluciones: DevolucionModelo[] = [];

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroCodinv: number | null = null;
  filtroCodpDevolucion: number | null = null;

  paginaPrestamos = 0;
  paginaDevoluciones = 0;

  cargandoPrestamos = false;
  cargandoDevoluciones = false;
  procesando = false;

  modalRegistrar = false;
  modalDetalle = false;
  modalConfirmacion = false;
  prestamoSeleccionado: PrestamoDevolucion | null = null;
  devolucionSeleccionada: DevolucionModelo | null = null;
  fechaDevolucion = this.fechaISO(new Date());
  codigosSeleccionados: number[] = [];

  ngOnInit(): void {
    this.cargarTodo();
  }

  cargarTodo(): void {
    this.cargarPrestamos();
    this.cargarDevoluciones();
  }

  cargarPrestamos(): void {
    this.cargandoPrestamos = true;
    this.devolucionService
      .listarPrestamos({
        desde: this.filtroDesde,
        hasta: this.filtroHasta,
        estudiante: this.filtroEstudiante,
        codinv: this.filtroCodinv,
        situacion: 'PRESTADOS',
      })
      .pipe(finalize(() => (this.cargandoPrestamos = false)))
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
    this.cargandoDevoluciones = true;
    this.devolucionService
      .listarDevoluciones(this.filtroCodpDevolucion)
      .pipe(finalize(() => (this.cargandoDevoluciones = false)))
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

  get prestamosPagina(): PrestamoDevolucion[] {
    return this.paginar(this.prestamos, this.paginaPrestamos);
  }

  get devolucionesPagina(): DevolucionModelo[] {
    return this.paginar(this.devoluciones, this.paginaDevoluciones);
  }

  get totalPaginasPrestamos(): number {
    return Math.max(1, Math.ceil(this.prestamos.length / this.tamanioPagina));
  }

  get totalPaginasDevoluciones(): number {
    return Math.max(1, Math.ceil(this.devoluciones.length / this.tamanioPagina));
  }

  get paginasPrestamos(): number[] {
    return Array.from({ length: this.totalPaginasPrestamos }, (_, indice) => indice);
  }

  get paginasDevoluciones(): number[] {
    return Array.from({ length: this.totalPaginasDevoluciones }, (_, indice) => indice);
  }

  cambiarPaginaPrestamos(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasPrestamos) this.paginaPrestamos = pagina;
  }

  cambiarPaginaDevoluciones(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasDevoluciones) this.paginaDevoluciones = pagina;
  }

  abrirRegistrar(prestamo: PrestamoDevolucion): void {
    this.prestamoSeleccionado = prestamo;
    this.fechaDevolucion = this.fechaISO(new Date());
    this.codigosSeleccionados = prestamo.detalles
      .filter((detalle) => detalle.estado === 1)
      .map((detalle) => detalle.codinv);
    this.modalRegistrar = true;
  }

  cerrarRegistrar(): void {
    if (this.procesando) return;
    this.modalRegistrar = false;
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
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
  }

  ejecutarConfirmacion(): void {
    if (this.procesando || !this.prestamoSeleccionado) return;
    this.procesando = true;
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
          this.modalRegistrar = false;
          this.prestamoSeleccionado = null;
          this.codigosSeleccionados = [];
          this.notificacion.exito('Devolución registrada correctamente.');
          this.cargarTodo();
        },
        error: (error) => {
          this.modalConfirmacion = false;
          this.notificacion.error(mensajeHttp(error, 'No se pudo registrar la devolución.'));
        },
      });
  }

  verDetalle(devolucion: DevolucionModelo): void {
    this.devolucionSeleccionada = devolucion;
    this.modalDetalle = true;
  }

  cerrarDetalle(): void {
    this.modalDetalle = false;
    this.devolucionSeleccionada = null;
  }

  private paginar<T>(lista: T[], pagina: number): T[] {
    const inicio = pagina * this.tamanioPagina;
    return lista.slice(inicio, inicio + this.tamanioPagina);
  }

  private fechaISO(fecha: Date): string {
    return fecha.toISOString().slice(0, 10);
  }
}
