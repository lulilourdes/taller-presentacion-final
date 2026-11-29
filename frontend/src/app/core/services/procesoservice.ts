import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Proceso } from '../models/proceso';

@Injectable({
  providedIn: 'root',
})
export class ProcesoService {
  private http = inject(HttpClient);

  private apiUrl = 'procesos';

  obtenerProcesos(): Observable<Proceso[]> {
    return this.http.get<Proceso[]>(this.apiUrl);
  }

  obtenerProcesoPorId(codp: number): Observable<Proceso> {
    return this.http.get<Proceso>(`${this.apiUrl}/${codp}`);
  }
}
