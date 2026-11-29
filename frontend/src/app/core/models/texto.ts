import { Tipo } from './tipo';

export interface AreaResumen {
  coda: number;
  nombre?: string;
  estado?: number;
}

export interface EditorialResumen {
  code: number;
  nombre?: string;
  estado?: number;
}

export interface Texto {
  codt: number;
  titulo: string;
  resumen?: string | null;
  isbn?: string | null;
  edicion?: number | null;
  fechapub?: string | null;
  estado: number;
  area: AreaResumen;
  editorial: EditorialResumen;
  tipo?: Tipo | null;
  codtipo?: number | null;
  docum?: string | null;
  autoresCodigos?: number[];
}

export interface TextoFormulario {
  titulo: string;
  resumen?: string | null;
  isbn?: string | null;
  edicion?: number | null;
  fechapub?: string | null;
  area: { coda: number } | null;
  editorial: { code: number } | null;
  codtipo: number | null;
  autoresCodigos: number[];
}
