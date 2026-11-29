import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { ProcesoVista } from '../../core/models/asignacion';
import { Menu } from '../../core/models/menu';
import { AsignacionService } from '../../core/services/asignacion';
import { MenuService } from '../../core/services/menuservice';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

type AccionMenu = 'guardar' | 'baja' | 'habilitar';

@Component({
  selector: 'app-menus',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './menus.html',
  styleUrl: './menus.css',
})
export class Menus implements OnInit {
  private readonly menuService = inject(MenuService);
  private readonly asignacionService = inject(AsignacionService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  menus: Menu[] = [];
  filtroNombre = '';
  filtroEstado = 'TODOS';
  pagina = 0;
  totalPages = 1;
  totalElements = 0;
  cargando = false;

  modalFormulario = false;
  modalConfirmacion = false;
  esEdicion = false;
  seleccionado: Menu | null = null;
  accionPendiente: AccionMenu = 'guardar';
  formulario: Partial<Menu> = { nombre: '' };
  procesando = false;

  modalProcesos = false;
  menuProcesos: Menu | null = null;
  procesosAsignados: ProcesoVista[] = [];
  procesosNoAsignados: ProcesoVista[] = [];
  filtroProcesoSi = '';
  filtroProcesoNo = '';
  paginaProcesoSi = 0;
  paginaProcesoNo = 0;
  totalPagesProcesoSi = 1;
  totalPagesProcesoNo = 1;
  totalProcesoSi = 0;
  totalProcesoNo = 0;
  cargandoProcesos = false;
  procesandoProceso = false;

  ngOnInit(): void {
    this.cargarMenus();
  }

  cargarMenus(): void {
    this.cargando = true;
    this.menuService
      .buscar(this.filtroNombre.trim(), this.filtroEstado, this.pagina)
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (pagina) => {
          this.menus = pagina.content;
          this.totalPages = Math.max(1, pagina.totalPages);
          this.totalElements = pagina.totalElements;
        },
        error: (error) => {
          this.menus = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los menús.'));
        },
      });
  }

  buscar(): void {
    this.pagina = 0;
    this.cargarMenus();
  }

  aplicarFiltros(): void {
    this.pagina = 0;
    this.cargarMenus();
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPages }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPages || this.pagina === pagina) return;
    this.pagina = pagina;
    this.cargarMenus();
  }

  abrirNuevo(): void {
    this.esEdicion = false;
    this.seleccionado = null;
    this.formulario = { nombre: '' };
    this.modalFormulario = true;
  }

  abrirEditar(menu: Menu): void {
    this.esEdicion = true;
    this.seleccionado = menu;
    this.formulario = { nombre: menu.nombre };
    this.modalFormulario = true;
  }

  cerrarFormulario(): void {
    if (this.procesando) return;
    this.modalFormulario = false;
  }

  guardar(): void {
    const nombre = (this.formulario.nombre ?? '').trim();
    if (!nombre || nombre.length > 40) {
      this.notificacion.error('El nombre del menú es obligatorio (máximo 40 caracteres).');
      return;
    }
    this.formulario.nombre = nombre;
    this.accionPendiente = 'guardar';
    this.modalConfirmacion = true;
  }

  pedirBaja(menu: Menu): void {
    this.seleccionado = menu;
    this.accionPendiente = 'baja';
    this.modalConfirmacion = true;
  }

  pedirHabilitar(menu: Menu): void {
    this.seleccionado = menu;
    this.accionPendiente = 'habilitar';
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
        ? this.esEdicion && this.seleccionado
          ? this.menuService.actualizar(this.seleccionado.codm, this.formulario)
          : this.menuService.guardar(this.formulario)
        : this.accionPendiente === 'baja'
          ? this.menuService.eliminar(this.seleccionado!.codm)
          : this.menuService.habilitar(this.seleccionado!.codm);

    peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
      next: () => {
        this.modalConfirmacion = false;
        this.modalFormulario = false;
        this.notificacion.exito('Operación realizada correctamente.');
        this.cargarMenus();
      },
      error: (error: unknown) => {
        this.modalConfirmacion = false;
        this.notificacion.error(mensajeHttp(error, 'No se pudo completar la operación.'));
      },
    });
  }

  // ===================== B-17 =====================

  abrirProcesos(menu: Menu): void {
    this.router.navigate(['/asignar-procesos'], { queryParams: { codm: menu.codm } });
  }

  cerrarProcesos(): void {
    this.modalProcesos = false;
    this.menuProcesos = null;
    this.procesosAsignados = [];
    this.procesosNoAsignados = [];
  }

  cargarProcesosAsignados(): void {
    if (!this.menuProcesos) return;
    this.cargandoProcesos = true;
    this.asignacionService
      .procesosDeMenu(
        this.menuProcesos.codm,
        'SI',
        this.filtroProcesoSi.trim(),
        this.paginaProcesoSi,
      )
      .pipe(finalize(() => (this.cargandoProcesos = false)))
      .subscribe({
        next: (pagina) => {
          this.procesosAsignados = pagina.content;
          this.totalPagesProcesoSi = Math.max(1, pagina.totalPages);
          this.totalProcesoSi = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los procesos asignados.'),
          );
        },
      });
  }

  cargarProcesosNoAsignados(): void {
    if (!this.menuProcesos) return;
    this.asignacionService
      .procesosDeMenu(
        this.menuProcesos.codm,
        'NO',
        this.filtroProcesoNo.trim(),
        this.paginaProcesoNo,
      )
      .subscribe({
        next: (pagina) => {
          this.procesosNoAsignados = pagina.content;
          this.totalPagesProcesoNo = Math.max(1, pagina.totalPages);
          this.totalProcesoNo = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los procesos no asignados.'),
          );
        },
      });
  }

  toggleProceso(proceso: ProcesoVista, asignado: boolean): void {
    if (!this.menuProcesos || this.procesandoProceso) return;
    this.procesandoProceso = true;
    this.asignacionService
      .asignarProceso(this.menuProcesos.codm, proceso.codp, asignado)
      .pipe(finalize(() => (this.procesandoProceso = false)))
      .subscribe({
        next: () => {
          this.notificacion.exito(
            asignado ? 'Proceso asignado al menú.' : 'Proceso removido del menú.',
          );
          this.cargarProcesosAsignados();
          this.cargarProcesosNoAsignados();
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudo actualizar la asignación.'));
        },
      });
  }

  buscarProcesosAsignados(): void {
    this.paginaProcesoSi = 0;
    this.cargarProcesosAsignados();
  }

  buscarProcesosNoAsignados(): void {
    this.paginaProcesoNo = 0;
    this.cargarProcesosNoAsignados();
  }

  paginaSi(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesProcesoSi) return;
    this.paginaProcesoSi = indice;
    this.cargarProcesosAsignados();
  }

  paginaNo(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesProcesoNo) return;
    this.paginaProcesoNo = indice;
    this.cargarProcesosNoAsignados();
  }

  get paginasSi(): number[] {
    return Array.from({ length: this.totalPagesProcesoSi }, (_, indice) => indice);
  }

  get paginasNo(): number[] {
    return Array.from({ length: this.totalPagesProcesoNo }, (_, indice) => indice);
  }
}
