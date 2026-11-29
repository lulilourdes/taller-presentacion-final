import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  EjemplarLibre,
  Estudiante,
  NuevoPrestamo,
  Prestamo,
} from '../models/prestamo';

export interface FiltrosPrestamo {
  desde?: string;
  hasta?: string;
  estudiante?: string;
  estado?: number | null;
}

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'prestamos';

  listar(filtros: FiltrosPrestamo): Observable<Prestamo[]> {
    const params = new URLSearchParams();
    if (filtros.desde) params.set('desde', filtros.desde);
    if (filtros.hasta) params.set('hasta', filtros.hasta);
    if (filtros.estudiante) params.set('estudiante', filtros.estudiante);
    if (filtros.estado !== null && filtros.estado !== undefined) {
      params.set('estado', String(filtros.estado));
    }
    return this.http.get<Prestamo[]>(`${this.apiUrl}?${params.toString()}`);
  }

  obtener(codp: number): Observable<Prestamo> {
    return this.http.get<Prestamo>(`${this.apiUrl}/${codp}`);
  }

  estudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>(`${this.apiUrl}/estudiantes`);
  }

  ejemplaresLibres(): Observable<EjemplarLibre[]> {
    return this.http.get<EjemplarLibre[]>(`${this.apiUrl}/ejemplares-libres`);
  }

  guardar(datos: NuevoPrestamo): Observable<Prestamo> {
    return this.http.post<Prestamo>(this.apiUrl, datos);
  }

  anular(codp: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${this.apiUrl}/${codp}/eliminar`, {});
  }
}
