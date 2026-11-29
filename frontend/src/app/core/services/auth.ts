import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest } from '../models/login-request';
import { AuthResponse } from '../models/auth-response';
import { Rol } from '../models/rol';
import { MenuService } from './menuservice';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private http = inject(HttpClient);
  private menuService = inject(MenuService);
  private apiUrl = 'auth';

  usuarioActual = signal<AuthResponse | null>(null);
  rolSeleccionado = signal<Rol | null>(null);
  menusActuales = computed(() => {
    return this.rolSeleccionado()?.menus || [];
  });

  constructor() {
    this.cargarEstadoInicial();
  }

  private cargarEstadoInicial(): void {
    const userGuardado = localStorage.getItem('usuario_actual');
    if (userGuardado) {
      try {
        this.usuarioActual.set(JSON.parse(userGuardado));
      } catch (e) {
        localStorage.removeItem('usuario_actual');
      }
    }

    const rolGuardado = localStorage.getItem('rol_activo');
    if (rolGuardado) {
      try {
        const rol = JSON.parse(rolGuardado) as Rol;
        this.seleccionarRol(rol);
      } catch (e) {
        localStorage.removeItem('rol_activo');
      }
    }
  }

  login(datos: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('auth/login', datos).pipe(
      tap((response) => {
        console.log('Respuesta del Backend:', response);

        if (response.status && response.token) {
          localStorage.setItem('token', response.token);
          localStorage.setItem('usuario_actual', JSON.stringify(response));
          this.usuarioActual.set(response);

          if (response.roles && response.roles.length > 0) {
            this.seleccionarRol(response.roles[0]);
          }
        }
      }),
    );
  }

  seleccionarRol(rol: Rol): void {
    const rolActual = { ...rol };
    this.rolSeleccionado.set(rolActual);
    localStorage.setItem('rol_activo', JSON.stringify(rolActual));

    // El login devuelve los menus del rol sin sus procesos; el sidebar necesita
    // MEPRO para mostrar los enlaces. Se recargan al elegir el rol.
    this.menuService.obtenerMenusPorRol(rol.codr).subscribe({
      next: (menus) => {
        const actualizado: Rol = { ...rol, menus };
        this.rolSeleccionado.set(actualizado);
        localStorage.setItem('rol_activo', JSON.stringify(actualizado));
      },
      error: () => {
        // Si falla la consulta se conservan los menus que vinieron en el login.
      },
    });
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('rol_activo');
    localStorage.removeItem('usuario_actual');
    this.usuarioActual.set(null);
    this.rolSeleccionado.set(null);
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token');
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }
}
