import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  FiltrosCatalogo,
  TextoCatalogo,
} from '../models/catalogo';
import { PageResponse } from '../models/page-response';
import { environment } from '../../../environment/environment';

export interface FiltrosBusquedaCatalogo {
  busqueda?: string;
  area?: number;
  editorial?: number;
  tipo?: number;
  autor?: number;
  pagina?: number;
}

@Injectable({ providedIn: 'root' })
export class CatalogoService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'catalogo';

  buscar(filtros: FiltrosBusquedaCatalogo): Observable<PageResponse<TextoCatalogo>> {
    const params = new URLSearchParams();
    params.set('busqueda', filtros.busqueda ?? '');
    params.set('area', String(filtros.area ?? 0));
    params.set('editorial', String(filtros.editorial ?? 0));
    params.set('tipo', String(filtros.tipo ?? 0));
    params.set('autor', String(filtros.autor ?? 0));
    params.set('pagina', String(filtros.pagina ?? 0));
    return this.http.get<PageResponse<TextoCatalogo>>(
      `${this.apiUrl}/buscar?${params.toString()}`,
    );
  }

  filtros(): Observable<FiltrosCatalogo> {
    return this.http.get<FiltrosCatalogo>(`${this.apiUrl}/filtros`);
  }

  obtener(codt: number): Observable<TextoCatalogo> {
    return this.http.get<TextoCatalogo>(`${this.apiUrl}/${codt}`);
  }

  // Se obtiene como Blob para poder incrustarlo en un iframe sin que
  // X-Frame-Options del backend bloquee la vista previa entre puertos.
  descargarDocumento(codt: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${codt}/documento`, { responseType: 'blob' });
  }

  documentoUrl(codt: number): string {
    return `${environment.apiUrl}/catalogo/${codt}/documento`;
  }
}
