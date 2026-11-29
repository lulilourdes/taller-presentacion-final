export interface PersonaResponse {
  codper: number;
  nombre: string;
  ap?: string | null;
  am?: string | null;
  ci?: number | null;
  genero: string;
  estado: number;
  tipoper?: string;
  foto?: string | null;
  tieneUsuario?: boolean;
  login?: string | null;
  telefonos?: string[] | null;
}

export interface PersonaCreate {
  nombre: string;
  ap?: string;
  am?: string;
  ci?: number;
  genero: string;
  tipoper: string;
  foto?: string;
  telefonos?: string[];
}
