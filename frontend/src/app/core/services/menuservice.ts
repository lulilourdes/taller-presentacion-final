import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Menu } from '../models/menu';
import { PageResponse } from '../models/page-response';

@Injectable({
  providedIn: 'root',
})
export class MenuService {
  private http = inject(HttpClient);
  private apiUrl = 'menus';

  obtenerMenus(): Observable<Menu[]> {
    return this.http.get<Menu[]>(this.apiUrl);
  }

  // Menus activos del rol con sus procesos activos (sidebar dinamico).
  obtenerMenusPorRol(codr: number): Observable<Menu[]> {
    return this.http.get<Menu[]>(`${this.apiUrl}/rol/${codr}`);
  }

  buscar(nombre: string, estado: string, pagina: number): Observable<PageResponse<Menu>> {
    const params = new URLSearchParams({ nombre, estado, pagina: String(pagina) });
    return this.http.get<PageResponse<Menu>>(`${this.apiUrl}/buscar?${params.toString()}`);
  }

  obtenerMenuPorId(codm: number): Observable<Menu> {
    return this.http.get<Menu>(`${this.apiUrl}/${codm}`);
  }

  guardar(menu: Partial<Menu>): Observable<Menu> {
    return this.http.post<Menu>(this.apiUrl, menu);
  }

  actualizar(codm: number, menu: Partial<Menu>): Observable<Menu> {
    return this.http.put<Menu>(`${this.apiUrl}/${codm}`, menu);
  }

  eliminar(codm: number): Observable<Menu> {
    return this.http.put<Menu>(`${this.apiUrl}/${codm}/eliminar`, {});
  }

  habilitar(codm: number): Observable<Menu> {
    return this.http.put<Menu>(`${this.apiUrl}/${codm}/habilitar`, {});
  }
}
