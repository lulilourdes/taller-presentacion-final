import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Editorial } from '../models/editorial';

@Injectable({
  providedIn: 'root',
})
export class EditorialService {
  private http = inject(HttpClient);
  private apiUrl = 'editoriales';

  listarTodos(): Observable<Editorial[]> {
    return this.http.get<Editorial[]>(this.apiUrl);
  }

  listarActivos(): Observable<Editorial[]> {
    return this.http.get<Editorial[]>(`${this.apiUrl}/activos`);
  }

  buscarPorId(code: number): Observable<Editorial> {
    return this.http.get<Editorial>(`${this.apiUrl}/${code}`);
  }

  guardar(editorial: Partial<Editorial>): Observable<Editorial> {
    return this.http.post<Editorial>(this.apiUrl, editorial);
  }

  actualizar(code: number, editorial: Partial<Editorial>): Observable<Editorial> {
    return this.http.put<Editorial>(`${this.apiUrl}/${code}`, editorial);
  }

  eliminar(code: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${code}/eliminar`, {});
  }

  habilitar(code: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${code}/habilitar`, {});
  }
}
