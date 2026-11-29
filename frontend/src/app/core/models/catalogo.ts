export interface AutorCatalogo {
  coda: number;
  nombre: string;
}

export interface TextoCatalogo {
  codt: number;
  titulo: string;
  resumen?: string | null;
  isbn?: string | null;
  edicion?: number | null;
  fechapub?: string | null;
  coda?: number | null;
  area?: string | null;
  code?: number | null;
  editorial?: string | null;
  codtipo?: number | null;
  tipo?: string | null;
  docum?: string | null;
  autores: AutorCatalogo[];
}

export interface OpcionCatalogo {
  codigo: number;
  nombre: string;
}

export interface FiltrosCatalogo {
  areas: OpcionCatalogo[];
  editoriales: OpcionCatalogo[];
  tipos: OpcionCatalogo[];
}
