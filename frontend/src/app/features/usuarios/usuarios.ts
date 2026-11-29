import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { RolVista, UsuarioVista } from '../../core/models/asignacion';
import { AsignacionService } from '../../core/services/asignacion';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.css',
})
export class Usuarios implements OnInit {
  private readonly asignacionService = inject(AsignacionService);
  private readonly notificacion = inject(NotificacionService);

  usuarios: UsuarioVista[] = [];
  filtroNombre = '';
  pagina = 0;
  totalPages = 1;
  totalElements = 0;
  cargando = false;

  modalRoles = false;
  usuarioSeleccionado: UsuarioVista | null = null;
  rolesAsignados: RolVista[] = [];
  rolesNoAsignados: RolVista[] = [];
  filtroRolSi = '';
  filtroRolNo = '';
  paginaRolSi = 0;
  paginaRolNo = 0;
  totalPagesRolSi = 1;
  totalPagesRolNo = 1;
  totalRolSi = 0;
  totalRolNo = 0;
  cargandoRoles = false;
  procesandoRol = false;

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando = true;
    this.asignacionService
      .usuariosAsignacion(this.filtroNombre.trim(), this.pagina)
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (pagina) => {
          this.usuarios = pagina.content;
          this.totalPages = Math.max(1, pagina.totalPages);
          this.totalElements = pagina.totalElements;
        },
        error: (error) => {
          this.usuarios = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los usuarios.'));
        },
      });
  }

  buscar(): void {
    this.pagina = 0;
    this.cargarUsuarios();
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPages }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPages || this.pagina === pagina) return;
    this.pagina = pagina;
    this.cargarUsuarios();
  }

  abrirRoles(usuario: UsuarioVista): void {
    this.usuarioSeleccionado = usuario;
    this.filtroRolSi = '';
    this.filtroRolNo = '';
    this.paginaRolSi = 0;
    this.paginaRolNo = 0;
    this.modalRoles = true;
    this.cargarRolesAsignados();
    this.cargarRolesNoAsignados();
  }

  cerrarRoles(): void {
    this.modalRoles = false;
    this.usuarioSeleccionado = null;
    this.rolesAsignados = [];
    this.rolesNoAsignados = [];
  }

  cargarRolesAsignados(): void {
    if (!this.usuarioSeleccionado) return;
    this.cargandoRoles = true;
    this.asignacionService
      .rolesDeUsuario(
        this.usuarioSeleccionado.login,
        'SI',
        this.filtroRolSi.trim(),
        this.paginaRolSi,
      )
      .pipe(finalize(() => (this.cargandoRoles = false)))
      .subscribe({
        next: (pagina) => {
          this.rolesAsignados = pagina.content;
          this.totalPagesRolSi = Math.max(1, pagina.totalPages);
          this.totalRolSi = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los roles asignados.'),
          );
        },
      });
  }

  cargarRolesNoAsignados(): void {
    if (!this.usuarioSeleccionado) return;
    this.asignacionService
      .rolesDeUsuario(
        this.usuarioSeleccionado.login,
        'NO',
        this.filtroRolNo.trim(),
        this.paginaRolNo,
      )
      .subscribe({
        next: (pagina) => {
          this.rolesNoAsignados = pagina.content;
          this.totalPagesRolNo = Math.max(1, pagina.totalPages);
          this.totalRolNo = pagina.totalElements;
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los roles no asignados.'),
          );
        },
      });
  }

  toggleRol(rol: RolVista, asignado: boolean): void {
    if (!this.usuarioSeleccionado || this.procesandoRol) return;
    this.procesandoRol = true;
    this.asignacionService
      .asignarRol(this.usuarioSeleccionado.login, rol.codr, asignado)
      .pipe(finalize(() => (this.procesandoRol = false)))
      .subscribe({
        next: () => {
          this.notificacion.exito(
            asignado ? 'Rol asignado al usuario.' : 'Rol removido del usuario.',
          );
          this.cargarRolesAsignados();
          this.cargarRolesNoAsignados();
          this.cargarUsuarios();
        },
        error: (error) => {
          this.notificacion.error(mensajeHttp(error, 'No se pudo actualizar la asignación.'));
        },
      });
  }

  buscarRolesAsignados(): void {
    this.paginaRolSi = 0;
    this.cargarRolesAsignados();
  }

  buscarRolesNoAsignados(): void {
    this.paginaRolNo = 0;
    this.cargarRolesNoAsignados();
  }

  paginaSi(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesRolSi) return;
    this.paginaRolSi = indice;
    this.cargarRolesAsignados();
  }

  paginaNo(indice: number): void {
    if (indice < 0 || indice >= this.totalPagesRolNo) return;
    this.paginaRolNo = indice;
    this.cargarRolesNoAsignados();
  }

  get paginasSi(): number[] {
    return Array.from({ length: this.totalPagesRolSi }, (_, indice) => indice);
  }

  get paginasNo(): number[] {
    return Array.from({ length: this.totalPagesRolNo }, (_, indice) => indice);
  }
}
