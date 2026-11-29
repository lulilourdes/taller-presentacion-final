import { Texto } from './texto';

export interface Ejemplar {
  codinv: number;
  disponible: number;
  estado: number;
  texto?: Texto | null;
  perResp: number;
  perAnula?: number | null;
}

export interface EjemplarFormulario {
  codinv: number | null;
  perResp: number | null;
}
