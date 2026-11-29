import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Tipo } from '../models/tipo';

@Injectable({
  providedIn: 'root',
})
export class TipoService {
  private http = inject(HttpClient);
  private apiUrl = 'tipos';

  listarTodos(): Observable<Tipo[]> {
    return this.http.get<Tipo[]>(this.apiUrl);
  }

  listarActivos(): Observable<Tipo[]> {
    return this.http.get<Tipo[]>(`${this.apiUrl}/activos`);
  }

  buscarPorId(codtipo: number): Observable<Tipo> {
    return this.http.get<Tipo>(`${this.apiUrl}/${codtipo}`);
  }

  guardar(tipo: Partial<Tipo>): Observable<Tipo> {
    return this.http.post<Tipo>(this.apiUrl, tipo);
  }

  actualizar(codtipo: number, tipo: Partial<Tipo>): Observable<Tipo> {
    return this.http.put<Tipo>(`${this.apiUrl}/${codtipo}`, tipo);
  }

  eliminar(codtipo: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codtipo}/eliminar`, {});
  }

  habilitar(codtipo: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codtipo}/habilitar`, {});
  }
}
