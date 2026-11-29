import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import {
  EjemplarLibre,
  Estudiante,
  NuevoPrestamo,
  Prestamo,
} from '../../core/models/prestamo';
import { NotificacionService } from '../../core/services/notificacion';
import { PrestamoService } from '../../core/services/prestamo';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css',
})
export class Prestamos implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly notificacion = inject(NotificacionService);

  prestamos: Prestamo[] = [];
  estudiantes: Estudiante[] = [];
  ejemplaresLibres: EjemplarLibre[] = [];

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroEstado: number | null = null;
  pagina = 0;
  readonly tamanioPagina = 15;
  cargando = false;
  procesando = false;

  modalNuevo = false;
  modalDetalle = false;
  modalConfirmacion = false;

  prestamoSeleccionado: Prestamo | null = null;
  formulario: NuevoPrestamo = this.formularioVacio();
  filtroEjemplar = '';
  accionPendiente: 'guardar' | 'anular' = 'guardar';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.prestamoService
      .listar({
        desde: this.filtroDesde,
        hasta: this.filtroHasta,
        estudiante: this.filtroEstudiante,
        estado: this.filtroEstado,
      })
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (prestamos) => {
          this.prestamos = prestamos;
          this.pagina = 0;
        },
        error: (error) => {
          this.prestamos = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los préstamos.'));
        },
      });
  }

  aplicarFiltros(): void {
    this.cargar();
  }

  get prestamosPagina(): Prestamo[] {
    const inicio = this.pagina * this.tamanioPagina;
    return this.prestamos.slice(inicio, inicio + this.tamanioPagina);
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.prestamos.length / this.tamanioPagina));
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPaginas }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPaginas) return;
    this.pagina = pagina;
  }

  get ejemplaresFiltrados(): EjemplarLibre[] {
    const filtro = this.filtroEjemplar.trim().toLowerCase();
    if (!filtro) return this.ejemplaresLibres;
    return this.ejemplaresLibres.filter(
      (e) =>
        e.titulo.toLowerCase().includes(filtro) || String(e.codinv).includes(filtro),
    );
  }

  get pendientes(): number {
    return this.prestamoSeleccionado?.detalles.filter((d) => d.estado === 1).length ?? 0;
  }

  abrirNuevo(): void {
    this.cargarCatalogosPrestamo();
    const hoy = new Date();
    const fin = new Date();
    fin.setDate(fin.getDate() + 7);
    this.formulario = {
      fecha: this.fechaISO(hoy),
      fini: this.fechaISO(hoy),
      ffin: this.fechaISO(fin),
      tipopres: 1,
      ci: null,
      codigosInventario: [],
    };
    this.filtroEjemplar = '';
    this.modalNuevo = true;
  }

  cargarCatalogosPrestamo(): void {
    this.prestamoService.estudiantes().subscribe({
      next: (estudiantes) => (this.estudiantes = estudiantes),
      error: (error) =>
        this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los estudiantes.')),
    });
    this.prestamoService.ejemplaresLibres().subscribe({
      next: (ejemplares) => (this.ejemplaresLibres = ejemplares),
      error: (error) =>
        this.notificacion.error(
          mensajeHttp(error, 'No se pudieron cargar los ejemplares disponibles.'),
        ),
    });
  }

  cerrarNuevo(): void {
    if (this.procesando) return;
    this.modalNuevo = false;
  }

  toggleEjemplar(codinv: number, event: Event): void {
    const marcado = (event.target as HTMLInputElement).checked;
    if (marcado) {
      if (!this.formulario.codigosInventario.includes(codinv)) {
        this.formulario.codigosInventario.push(codinv);
      }
    } else {
      this.formulario.codigosInventario = this.formulario.codigosInventario.filter(
        (item) => item !== codinv,
      );
    }
  }

  guardar(): void {
    if (!this.formulario.fecha || !this.formulario.fini || !this.formulario.ffin) {
      this.notificacion.error('Ingrese la fecha, el inicio y el fin del préstamo.');
      return;
    }
    if (this.formulario.fini > this.formulario.ffin) {
      this.notificacion.error('La fecha de inicio no puede ser posterior al fin.');
      return;
    }
    if (!this.formulario.ci) {
      this.notificacion.error('Seleccione el estudiante.');
      return;
    }
    if (this.formulario.codigosInventario.length === 0) {
      this.notificacion.error('Seleccione al menos un ejemplar.');
      return;
    }
    this.accionPendiente = 'guardar';
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
  }

  ejecutarConfirmacion(): void {
    if (this.procesando) return;
    this.procesando = true;

    const peticion: Observable<unknown> =
      this.accionPendiente === 'guardar'
        ? this.prestamoService.guardar(this.formulario)
        : this.prestamoService.anular(this.prestamoSeleccionado!.codp);

    peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
      next: () => {
        this.modalConfirmacion = false;
        this.modalNuevo = false;
        this.notificacion.exito(
          this.accionPendiente === 'guardar'
            ? 'Préstamo registrado correctamente.'
            : 'Préstamo anulado correctamente.',
        );
        this.cargar();
      },
      error: (error: unknown) => {
        this.modalConfirmacion = false;
        this.notificacion.error(mensajeHttp(error, 'No se pudo completar la operación.'));
      },
    });
  }

  verDetalle(prestamo: Prestamo): void {
    this.prestamoSeleccionado = prestamo;
    this.prestamoService.obtener(prestamo.codp).subscribe({
      next: (detalle) => {
        this.prestamoSeleccionado = detalle;
        this.modalDetalle = true;
      },
      error: (error) => {
        this.notificacion.error(mensajeHttp(error, 'No se pudo cargar el préstamo.'));
      },
    });
  }

  cerrarDetalle(): void {
    this.modalDetalle = false;
    this.prestamoSeleccionado = null;
  }

  pedirAnular(prestamo: Prestamo): void {
    this.prestamoSeleccionado = prestamo;
    this.accionPendiente = 'anular';
    this.modalConfirmacion = true;
  }

  tipoPrestamo(tipo: number): string {
    return tipo === 1 ? 'Normal' : 'Especial';
  }

  private formularioVacio(): NuevoPrestamo {
    return {
      fecha: '',
      fini: '',
      ffin: '',
      tipopres: 1,
      ci: null,
      codigosInventario: [],
    };
  }

  private fechaISO(fecha: Date): string {
    return fecha.toISOString().slice(0, 10);
  }
}
