import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Ejemplar, EjemplarFormulario } from '../models/ejemplar';

@Injectable({ providedIn: 'root' })
export class EjemplarService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'ejemplares';

  listar(codt: number, estado?: number | null): Observable<Ejemplar[]> {
    const query = estado === null || estado === undefined ? '' : `&estado=${estado}`;
    return this.http.get<Ejemplar[]>(`${this.apiUrl}?codt=${codt}${query}`);
  }

  obtener(codinv: number): Observable<Ejemplar> {
    return this.http.get<Ejemplar>(`${this.apiUrl}/${codinv}`);
  }

  guardar(codt: number, datos: EjemplarFormulario): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(`${this.apiUrl}?codt=${codt}`, datos);
  }

  actualizarInventario(codinv: number, nuevo: number): Observable<Ejemplar> {
    return this.http.put<Ejemplar>(`${this.apiUrl}/${codinv}?nuevo=${nuevo}`, {});
  }

  eliminar(codinv: number, perAnula: number): Observable<Ejemplar> {
    return this.http.put<Ejemplar>(
      `${this.apiUrl}/${codinv}/eliminar?perAnula=${perAnula}`,
      {},
    );
  }

  habilitar(codinv: number): Observable<Ejemplar> {
    return this.http.put<Ejemplar>(`${this.apiUrl}/${codinv}/habilitar`, {});
  }
}
