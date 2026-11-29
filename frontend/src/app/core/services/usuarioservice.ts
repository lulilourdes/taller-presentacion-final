import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AccesoDTO } from '../models/acceso-dto';
export interface ApiResponse {
  message?: string;
  error?: string;
}

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'usuarios';

  asignarAcceso(dto: AccesoDTO): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/asignar-acceso`, dto);
  }

  modificarAcceso(dto: AccesoDTO): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/modificar-acceso`, dto);
  }
}
