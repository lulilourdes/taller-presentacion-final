export interface DetalleDevolucion {
  codinv: number;
  titulo: string;
  estado: number;
}

export interface PrestamoDevolucion {
  codp: number;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
  ci: number;
  estudiante: string;
  detalles: DetalleDevolucion[];
  pendientes: number;
  devueltos: number;
}

export interface Devolucion {
  codd: number;
  fecha: string;
  estado: number;
  login: string;
  codp: number;
  detalles: DetalleDevolucion[];
}

export interface AnulacionDevolucion {
  codd: number;
  fecha: string;
  estado: number;
  codp: number;
  estudiante: string;
  detalles: DetalleDevolucion[];
}

export interface SolicitudDevolucion {
  codp: number;
  fecha: string;
  codigosInventario: number[];
}
