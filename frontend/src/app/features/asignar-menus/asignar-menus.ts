import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { MenuVista } from '../../core/models/asignacion';
import { Rol } from '../../core/models/rol';
import { AsignacionService } from '../../core/services/asignacion';
import { NotificacionService } from '../../core/services/notificacion';
import { RolService } from '../../core/services/rolservice';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-asignar-menus',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asignar-menus.html',
  styleUrl: './asignar-menus.css',
})
export class AsignarMenus implements OnInit {
  private readonly rolService = inject(RolService);
  private readonly asignacionService = inject(AsignacionService);
  private readonly notificacion = inject(NotificacionService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  roles: Rol[] = [];
  codrSeleccionado: number | null = null;
  rolSeleccionado: Rol | null = null;
  cargandoRoles = false;

  menusAsignados: MenuVista[] = [];
  menusNoAsignados: MenuVista[] = [];
  filtroMenuSi = '';
  filtroMenuNo = '';
  paginaMenuSi = 0;
  paginaMenuNo = 0;
  totalPagesMenuSi = 1;
  totalPagesMenuNo = 1;
  totalMenuSi = 0;
  totalMenuNo = 0;
  cargandoMenus = false;
  procesandoMenu = false;

  ngOnInit(): void {
    this.cargarRoles();
    this.route.queryParamMap.subscribe((params) => {
      const codr = Number(params.get('codr'));
      if (codr > 0) {
        this.codrSeleccionado = codr;
        this.seleccionarRol(codr);
      }
    });
  }

  cargarRoles(): void {
    this.cargandoRoles = true;
    this.rolService
      .listarTodos()
      .pipe(finalize(() => (this.cargandoRoles = false)))
      .subscribe({
        next: (roles) => {
          this.roles = roles;
          if (this.codrSeleccionado) {
            this.seleccionarRol(this.codrSeleccionado);
          }
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los roles.'));
        },
      });
  }

  seleccionarRol(codr: number | null): void {
    this.codrSeleccionado = codr ? Number(codr) : null;
    this.rolSeleccionado = this.roles.find((rol) => rol.codr === this.codrSeleccionado) ?? null;
    this.filtroMenuSi = '';
    this.filtroMenuNo = '';
    this.paginaMenuSi = 0;
    this.paginaMenuNo = 0;
    this.menusAsignados = [];
    this.menusNoAsignados = [];
    if (this.rolSeleccionado) {
      this.cargarMenusAsignados();
      this.cargarMenusNoAsignados();
    }
  }

  cargarMenusAsignados(): void {
    if (!this.rolSeleccionado) return;
    this.cargandoMenus = true;
    this.asignacionService
      .menusDeRol(this.rolSeleccionado.codr, 'SI', this.filtroMenuSi.trim(), this.paginaMenuSi)
      .pipe(finalize(() => (this.cargandoMenus = false)))
      .subscribe({
        next: (pagina) => {
          this.menusAsignados = pagina.content;
          this.totalPagesMenuSi = Math.max(1, pagina.totalPages);
          this.totalMenuSi = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los menús asignados.'),
          );
        },
      });
  }

  cargarMenusNoAsignados(): void {
    if (!this.rolSeleccionado) return;
    this.asignacionService
      .menusDeRol(this.rolSeleccionado.codr, 'NO', this.filtroMenuNo.trim(), this.paginaMenuNo)
      .subscribe({
        next: (pagina) => {
          this.menusNoAsignados = pagina.content;
          this.totalPagesMenuNo = Math.max(1, pagina.totalPages);
          this.totalMenuNo = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los menús no asignados.'),
          );
        },
      });
  }

  toggleMenu(menu: MenuVista, asignado: boolean): void {
    if (!this.rolSeleccionado || this.procesandoMenu) return;
    this.procesandoMenu = true;
    this.asignacionService
      .asignarMenu(this.rolSeleccionado.codr, menu.codm, asignado)
      .pipe(finalize(() => (this.procesandoMenu = false)))
      .subscribe({
        next: () => {
          this.notificacion.exito(
            asignado ? 'Menú asignado al rol.' : 'Menú removido del rol.',
          );
          this.cargarMenusAsignados();
          this.cargarMenusNoAsignados();
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudo actualizar la asignación.'));
        },
      });
  }

  buscarMenusAsignados(): void {
    this.paginaMenuSi = 0;
    this.cargarMenusAsignados();
  }

  buscarMenusNoAsignados(): void {
    this.paginaMenuNo = 0;
    this.cargarMenusNoAsignados();
  }

  paginaSi(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesMenuSi) return;
    this.paginaMenuSi = indice;
    this.cargarMenusAsignados();
  }

  paginaNo(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesMenuNo) return;
    this.paginaMenuNo = indice;
    this.cargarMenusNoAsignados();
  }

  get paginasSi(): number[] {
    return Array.from({ length: this.totalPagesMenuSi }, (_, indice) => indice);
  }

  get paginasNo(): number[] {
    return Array.from({ length: this.totalPagesMenuNo }, (_, indice) => indice);
  }

  irAroles(): void {
    this.router.navigate(['/roles']);
  }
}
