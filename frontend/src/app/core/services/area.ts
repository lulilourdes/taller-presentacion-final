import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Area } from '../models/area';

@Injectable({
  providedIn: 'root',
})
export class AreaService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'areas';

  listarTodos(): Observable<Area[]> {
    return this.http.get<Area[]>(this.apiUrl);
  }

  listarActivos(): Observable<Area[]> {
    return this.http.get<Area[]>(`${this.apiUrl}/activos`);
  }

  buscarPorId(coda: number): Observable<Area> {
    return this.http.get<Area>(`${this.apiUrl}/${coda}`);
  }

  guardar(area: Partial<Area>): Observable<Area> {
    return this.http.post<Area>(this.apiUrl, area);
  }

  actualizar(coda: number, area: Partial<Area>): Observable<Area> {
    return this.http.put<Area>(`${this.apiUrl}/${coda}`, area);
  }

  eliminar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/eliminar`, {});
  }

  habilitar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/habilitar`, {});
  }
}
