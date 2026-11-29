export interface Estudiante {
  ci: number;
  nombre: string;
}

export interface EjemplarLibre {
  codinv: number;
  titulo: string;
}

export interface DetallePrestamo {
  codinv: number;
  titulo: string;
  estado: number;
}

export interface Prestamo {
  codp: number;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
  ci: number;
  estudiante: string;
  login: string;
  detalles: DetallePrestamo[];
}

export interface NuevoPrestamo {
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  ci: number | null;
  codigosInventario: number[];
}
