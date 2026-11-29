import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PersonaResponse, PersonaCreate } from '../models/persona';

export interface FotoSubida {
  foto: string;
  url?: string;
  error?: string;
}

@Injectable({
  providedIn: 'root',
})
export class PersonaService {
  private http = inject(HttpClient);

  private readonly apiUrl = 'personas';
  subirFoto(archivo: File): Observable<FotoSubida> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    return this.http.post<FotoSubida>(`${this.apiUrl}/foto`, formData);
  }

  listarTodas(): Observable<PersonaResponse[]> {
    return this.http.get<PersonaResponse[]>(this.apiUrl);
  }

  guardarPersona(persona: PersonaCreate): Observable<PersonaResponse> {
    return this.http.post<PersonaResponse>(this.apiUrl, persona);
  }

  actualizarPersona(codper: number, persona: PersonaCreate): Observable<PersonaResponse> {
    return this.http.put<PersonaResponse>(`${this.apiUrl}/${codper}`, persona);
  }

  cambiarEstado(codper: number, estado: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${codper}/estado?estado=${estado}`, {});
  }

  eliminarPersona(codper: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${codper}`);
  }
}
