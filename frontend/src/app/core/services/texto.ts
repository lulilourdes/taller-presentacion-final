import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Texto, TextoFormulario } from '../models/texto';
import { PageResponse } from '../models/page-response';

export interface FiltrosTexto {
  busqueda?: string;
  area?: number;
  editorial?: number;
  tipo?: number;
  estado?: number;
  pagina?: number;
}

@Injectable({ providedIn: 'root' })
export class TextoService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'textos';

  listarTodos(): Observable<Texto[]> {
    return this.http.get<Texto[]>(this.apiUrl);
  }

  buscar(filtros: FiltrosTexto): Observable<PageResponse<Texto>> {
    let params = new URLSearchParams();
    params = this.agregar(params, 'busqueda', filtros.busqueda ?? '');
    params = this.agregar(params, 'area', filtros.area ?? 0);
    params = this.agregar(params, 'editorial', filtros.editorial ?? 0);
    params = this.agregar(params, 'tipo', filtros.tipo ?? 0);
    params = this.agregar(params, 'estado', filtros.estado ?? -1);
    params = this.agregar(params, 'pagina', filtros.pagina ?? 0);
    return this.http.get<PageResponse<Texto>>(`${this.apiUrl}/buscar?${params.toString()}`);
  }

  obtener(codt: number): Observable<Texto> {
    return this.http.get<Texto>(`${this.apiUrl}/${codt}`);
  }

  guardarCompleto(datos: TextoFormulario, archivo?: File | null): Observable<Texto> {
    return this.http.post<Texto>(`${this.apiUrl}/completo`, this.formData(datos, archivo));
  }

  actualizarCompleto(
    codt: number,
    datos: TextoFormulario,
    archivo?: File | null,
  ): Observable<Texto> {
    return this.http.put<Texto>(
      `${this.apiUrl}/${codt}/completo`,
      this.formData(datos, archivo),
    );
  }

  eliminar(codt: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codt}/eliminar`, {});
  }

  habilitar(codt: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codt}/habilitar`, {});
  }

  descargarDocumento(codt: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${codt}/documento`, { responseType: 'blob' });
  }

  private formData(datos: TextoFormulario, archivo?: File | null): FormData {
    const formData = new FormData();
    formData.append(
      'datos',
      new Blob([JSON.stringify(datos)], { type: 'application/json' }),
    );
    if (archivo) {
      formData.append('archivo', archivo, archivo.name);
    }
    return formData;
  }

  private agregar(
    params: URLSearchParams,
    clave: string,
    valor: string | number,
  ): URLSearchParams {
    params.set(clave, String(valor));
    return params;
  }
}
