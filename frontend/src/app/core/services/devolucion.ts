import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AnulacionDevolucion,
  Devolucion,
  PrestamoDevolucion,
  SolicitudDevolucion,
} from '../models/devolucion';

export interface FiltrosPrestamoDevolucion {
  desde?: string;
  hasta?: string;
  estudiante?: string;
  codinv?: number | null;
  situacion?: string;
}

@Injectable({ providedIn: 'root' })
export class DevolucionService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'devoluciones';

  listarPrestamos(filtros: FiltrosPrestamoDevolucion): Observable<PrestamoDevolucion[]> {
    const params = new URLSearchParams();
    if (filtros.desde) params.set('desde', filtros.desde);
    if (filtros.hasta) params.set('hasta', filtros.hasta);
    if (filtros.estudiante) params.set('estudiante', filtros.estudiante);
    if (filtros.codinv !== null && filtros.codinv !== undefined) {
      params.set('codinv', String(filtros.codinv));
    }
    if (filtros.situacion) params.set('situacion', filtros.situacion);
    return this.http.get<PrestamoDevolucion[]>(
      `${this.apiUrl}/prestamos?${params.toString()}`,
    );
  }

  obtenerPrestamo(codp: number): Observable<PrestamoDevolucion> {
    return this.http.get<PrestamoDevolucion>(`${this.apiUrl}/prestamos/${codp}`);
  }

  listarDevoluciones(codp?: number | null): Observable<Devolucion[]> {
    const query = codp ? `?codp=${codp}` : '';
    return this.http.get<Devolucion[]>(`${this.apiUrl}${query}`);
  }

  guardar(solicitud: SolicitudDevolucion): Observable<Devolucion> {
    return this.http.post<Devolucion>(this.apiUrl, solicitud);
  }

  listarAnulaciones(
    desde?: string,
    hasta?: string,
    estudiante?: string,
    estado = 'TODOS',
  ): Observable<AnulacionDevolucion[]> {
    const params = new URLSearchParams();
    if (desde) params.set('desde', desde);
    if (hasta) params.set('hasta', hasta);
    if (estudiante) params.set('estudiante', estudiante);
    params.set('estado', estado);
    return this.http.get<AnulacionDevolucion[]>(
      `${this.apiUrl}/anulaciones?${params.toString()}`,
    );
  }

  anular(codd: number): Observable<Devolucion> {
    return this.http.put<Devolucion>(`${this.apiUrl}/${codd}/anular`, {});
  }
}
