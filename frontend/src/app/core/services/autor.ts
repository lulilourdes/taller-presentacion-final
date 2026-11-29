import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Autor } from '../models/autor';

@Injectable({
  providedIn: 'root',
})
export class AutorService {
  private http = inject(HttpClient);
  private apiUrl = 'autores';

  listarTodos(): Observable<Autor[]> {
    return this.http.get<Autor[]>(this.apiUrl);
  }

  listarActivos(): Observable<Autor[]> {
    return this.http.get<Autor[]>(`${this.apiUrl}/activos`);
  }

  buscarPorId(coda: number): Observable<Autor> {
    return this.http.get<Autor>(`${this.apiUrl}/${coda}`);
  }

  guardar(autor: Partial<Autor>): Observable<Autor> {
    return this.http.post<Autor>(this.apiUrl, autor);
  }

  actualizar(coda: number, autor: Partial<Autor>): Observable<Autor> {
    return this.http.put<Autor>(`${this.apiUrl}/${coda}`, autor);
  }

  eliminar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/eliminar`, {});
  }

  habilitar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/habilitar`, {});
  }
}
