import { Injectable, signal } from '@angular/core';

export type ToastTipo = 'success' | 'danger' | 'warning' | 'info';

export interface ToastItem {
  id: number;
  mensaje: string;
  tipo: ToastTipo;
}

@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private readonly _items = signal<ToastItem[]>([]);
  readonly items = this._items.asReadonly();
  private secuencia = 0;

  mostrar(mensaje: string, tipo: ToastTipo = 'success', duracion = 3000): void {
    const id = ++this.secuencia;
    this._items.update((lista) => [...lista, { id, mensaje, tipo }]);
    window.setTimeout(() => this.cerrar(id), duracion);
  }

  exito(mensaje: string): void {
    this.mostrar(mensaje, 'success');
  }

  error(mensaje: string): void {
    this.mostrar(mensaje, 'danger', 3500);
  }

  advertencia(mensaje: string): void {
    this.mostrar(mensaje, 'warning');
  }

  info(mensaje: string): void {
    this.mostrar(mensaje, 'info');
  }

  cerrar(id: number): void {
    this._items.update((lista) => lista.filter((item) => item.id !== id));
  }
}
