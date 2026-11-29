import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { MenuVista } from '../../core/models/asignacion';
import { Rol } from '../../core/models/rol';
import { AsignacionService } from '../../core/services/asignacion';
import { NotificacionService } from '../../core/services/notificacion';
import { RolService } from '../../core/services/rolservice';
import { mensajeHttp } from '../../core/utils/http-error';

type AccionRol = 'guardar' | 'baja' | 'habilitar';

@Component({
  selector: 'app-roles',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './roles.html',
  styleUrl: './roles.css',
})
export class Roles implements OnInit {
  private readonly rolService = inject(RolService);
  private readonly asignacionService = inject(AsignacionService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  roles: Rol[] = [];
  filtroNombre = '';
  filtroEstado = 'TODOS';
  pagina = 0;
  totalPages = 1;
  totalElements = 0;
  cargando = false;

  modalFormulario = false;
  modalConfirmacion = false;
  esEdicion = false;
  seleccionado: Rol | null = null;
  accionPendiente: AccionRol = 'guardar';
  formulario: Partial<Rol> = { nombre: '' };
  procesando = false;

  modalMenus = false;
  rolMenus: Rol | null = null;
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
  }

  cargarRoles(): void {
    this.cargando = true;
    this.rolService
      .buscar(this.filtroNombre.trim(), this.filtroEstado, this.pagina)
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (pagina) => {
          this.roles = pagina.content;
          this.totalPages = Math.max(1, pagina.totalPages);
          this.totalElements = pagina.totalElements;
        },
        error: (error) => {
          this.roles = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los roles.'));
        },
      });
  }

  buscar(): void {
    this.pagina = 0;
    this.cargarRoles();
  }

  aplicarFiltros(): void {
    this.pagina = 0;
    this.cargarRoles();
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPages }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPages || this.pagina === pagina) return;
    this.pagina = pagina;
    this.cargarRoles();
  }

  abrirNuevo(): void {
    this.esEdicion = false;
    this.seleccionado = null;
    this.formulario = { nombre: '' };
    this.modalFormulario = true;
  }

  abrirEditar(rol: Rol): void {
    this.esEdicion = true;
    this.seleccionado = rol;
    this.formulario = { nombre: rol.nombre };
    this.modalFormulario = true;
  }

  cerrarFormulario(): void {
    if (this.procesando) return;
    this.modalFormulario = false;
  }

  guardar(): void {
    const nombre = (this.formulario.nombre ?? '').trim();
    if (!nombre || nombre.length > 40) {
      this.notificacion.error('El nombre del rol es obligatorio (máximo 40 caracteres).');
      return;
    }
    this.formulario.nombre = nombre;
    this.accionPendiente = 'guardar';
    this.modalConfirmacion = true;
  }

  pedirBaja(rol: Rol): void {
    this.seleccionado = rol;
    this.accionPendiente = 'baja';
    this.modalConfirmacion = true;
  }

  pedirHabilitar(rol: Rol): void {
    this.seleccionado = rol;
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
          ? this.rolService.actualizar(this.seleccionado.codr, this.formulario)
          : this.rolService.guardar(this.formulario)
        : this.accionPendiente === 'baja'
          ? this.rolService.eliminar(this.seleccionado!.codr)
          : this.rolService.habilitar(this.seleccionado!.codr);

    peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
      next: () => {
        this.modalConfirmacion = false;
        this.modalFormulario = false;
        this.notificacion.exito('Operación realizada correctamente.');
        this.cargarRoles();
      },
      error: (error: unknown) => {
        this.modalConfirmacion = false;
        this.notificacion.error(mensajeHttp(error, 'No se pudo completar la operación.'));
      },
    });
  }

  // ===================== B-18 =====================

  abrirMenus(rol: Rol): void {
    this.router.navigate(['/asignar-menus'], { queryParams: { codr: rol.codr } });
  }

  cerrarMenus(): void {
    this.modalMenus = false;
    this.rolMenus = null;
    this.menusAsignados = [];
    this.menusNoAsignados = [];
  }

  cargarMenusAsignados(): void {
    if (!this.rolMenus) return;
    this.cargandoMenus = true;
    this.asignacionService
      .menusDeRol(this.rolMenus.codr, 'SI', this.filtroMenuSi.trim(), this.paginaMenuSi)
      .pipe(finalize(() => (this.cargandoMenus = false)))
      .subscribe({
        next: (pagina) => {
          this.menusAsignados = pagina.content;
          this.totalPagesMenuSi = Math.max(1, pagina.totalPages);
          this.totalMenuSi = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los menús asignados.'));
        },
      });
  }

  cargarMenusNoAsignados(): void {
    if (!this.rolMenus) return;
    this.asignacionService
      .menusDeRol(this.rolMenus.codr, 'NO', this.filtroMenuNo.trim(), this.paginaMenuNo)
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
    if (!this.rolMenus || this.procesandoMenu) return;
    this.procesandoMenu = true;
    this.asignacionService
      .asignarMenu(this.rolMenus.codr, menu.codm, asignado)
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
}
