import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Menu } from '../../core/models/menu';
import { ProcesoVista } from '../../core/models/asignacion';
import { AsignacionService } from '../../core/services/asignacion';
import { MenuService } from '../../core/services/menuservice';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-asignar-procesos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asignar-procesos.html',
  styleUrl: './asignar-procesos.css',
})
export class AsignarProcesos implements OnInit {
  private readonly menuService = inject(MenuService);
  private readonly asignacionService = inject(AsignacionService);
  private readonly notificacion = inject(NotificacionService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  menus: Menu[] = [];
  codmSeleccionado: number | null = null;
  menuSeleccionado: Menu | null = null;
  cargandoMenus = false;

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
    this.route.queryParamMap.subscribe((params) => {
      const codm = Number(params.get('codm'));
      if (codm > 0) {
        this.codmSeleccionado = codm;
        this.seleccionarMenu(codm);
      }
    });
  }

  cargarMenus(): void {
    this.cargandoMenus = true;
    this.menuService
      .obtenerMenus()
      .pipe(finalize(() => (this.cargandoMenus = false)))
      .subscribe({
        next: (menus) => {
          this.menus = menus;
          if (this.codmSeleccionado) {
            this.seleccionarMenu(this.codmSeleccionado);
          }
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los menús.'));
        },
      });
  }

  seleccionarMenu(codm: number | null): void {
    this.codmSeleccionado = codm ? Number(codm) : null;
    this.menuSeleccionado = this.menus.find((menu) => menu.codm === this.codmSeleccionado) ?? null;
    this.filtroProcesoSi = '';
    this.filtroProcesoNo = '';
    this.paginaProcesoSi = 0;
    this.paginaProcesoNo = 0;
    this.procesosAsignados = [];
    this.procesosNoAsignados = [];
    if (this.menuSeleccionado) {
      this.cargarProcesosAsignados();
      this.cargarProcesosNoAsignados();
    }
  }

  cargarProcesosAsignados(): void {
    if (!this.menuSeleccionado) return;
    this.cargandoProcesos = true;
    this.asignacionService
      .procesosDeMenu(
        this.menuSeleccionado.codm,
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
    if (!this.menuSeleccionado) return;
    this.asignacionService
      .procesosDeMenu(
        this.menuSeleccionado.codm,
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
    if (!this.menuSeleccionado || this.procesandoProceso) return;
    this.procesandoProceso = true;
    this.asignacionService
      .asignarProceso(this.menuSeleccionado.codm, proceso.codp, asignado)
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

  irAmenus(): void {
    this.router.navigate(['/menus']);
  }
}
