import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AsignacionPage,
  MenuVista,
  ProcesoVista,
  RolVista,
  UsuarioVista,
} from '../models/asignacion';

@Injectable({ providedIn: 'root' })
export class AsignacionService {
  private http = inject(HttpClient);

  // B-17: procesos de un menu
  procesosDeMenu(
    codm: number,
    situacion: string,
    nombre: string,
    pagina: number,
  ): Observable<AsignacionPage<ProcesoVista>> {
    const params = new URLSearchParams({
      situacion,
      nombre,
      pagina: String(pagina),
    });
    return this.http.get<AsignacionPage<ProcesoVista>>(
      `menus/${codm}/procesos?${params.toString()}`,
    );
  }

  asignarProceso(codm: number, codp: number, asignado: boolean): Observable<ProcesoVista> {
    return this.http.put<ProcesoVista>(
      `menus/${codm}/procesos/${codp}?asignado=${asignado}`,
      {},
    );
  }

  // B-18: menus de un rol
  menusDeRol(
    codr: number,
    situacion: string,
    nombre: string,
    pagina: number,
  ): Observable<AsignacionPage<MenuVista>> {
    const params = new URLSearchParams({
      situacion,
      nombre,
      pagina: String(pagina),
    });
    return this.http.get<AsignacionPage<MenuVista>>(
      `roles/${codr}/menus?${params.toString()}`,
    );
  }

  asignarMenu(codr: number, codm: number, asignado: boolean): Observable<MenuVista> {
    return this.http.put<MenuVista>(
      `roles/${codr}/menus/${codm}?asignado=${asignado}`,
      {},
    );
  }

  // B-19: usuarios y roles
  usuariosAsignacion(nombre: string, pagina: number): Observable<AsignacionPage<UsuarioVista>> {
    const params = new URLSearchParams({ nombre, pagina: String(pagina) });
    return this.http.get<AsignacionPage<UsuarioVista>>(
      `usuarios/asignacion?${params.toString()}`,
    );
  }

  rolesDeUsuario(
    login: string,
    situacion: string,
    nombre: string,
    pagina: number,
  ): Observable<AsignacionPage<RolVista>> {
    const params = new URLSearchParams({
      situacion,
      nombre,
      pagina: String(pagina),
    });
    return this.http.get<AsignacionPage<RolVista>>(
      `usuarios/${encodeURIComponent(login)}/roles?${params.toString()}`,
    );
  }

  asignarRol(login: string, codr: number, asignado: boolean): Observable<RolVista> {
    return this.http.put<RolVista>(
      `usuarios/${encodeURIComponent(login)}/roles/${codr}?asignado=${asignado}`,
      {},
    );
  }
}
