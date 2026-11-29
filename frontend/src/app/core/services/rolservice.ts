import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Rol } from '../models/rol';
import { PageResponse } from '../models/page-response';

@Injectable({
  providedIn: 'root',
})
export class RolService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'roles';

  listarTodos(): Observable<Rol[]> {
    return this.http.get<Rol[]>(this.apiUrl);
  }

  listarActivos(): Observable<Rol[]> {
    return this.http.get<Rol[]>(`${this.apiUrl}/activos`);
  }

  buscarPorId(codr: number): Observable<Rol> {
    return this.http.get<Rol>(`${this.apiUrl}/${codr}`);
  }

  buscar(nombre: string, estado: string, pagina: number): Observable<PageResponse<Rol>> {
    const params = new URLSearchParams({ nombre, estado, pagina: String(pagina) });
    return this.http.get<PageResponse<Rol>>(`${this.apiUrl}/buscar?${params.toString()}`);
  }

  guardar(rol: Partial<Rol>): Observable<Rol> {
    return this.http.post<Rol>(this.apiUrl, rol);
  }

  actualizar(codr: number, rol: Partial<Rol>): Observable<Rol> {
    return this.http.put<Rol>(`${this.apiUrl}/${codr}`, rol);
  }

  eliminar(codr: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codr}/eliminar`, {});
  }

  habilitar(codr: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codr}/habilitar`, {});
  }
}
