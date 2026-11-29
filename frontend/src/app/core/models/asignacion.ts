export interface ProcesoVista {
  codp: number;
  nombre: string;
  enlace: string;
  estado: number;
  asignado: boolean;
}

export interface MenuVista {
  codm: number;
  nombre: string;
  estado: number;
  asignado: boolean;
}

export interface RolMini {
  codr: number;
  nombre: string;
}

export interface UsuarioVista {
  login: string;
  nombre: string;
  estado: number;
  roles: RolMini[];
}

export interface RolVista {
  codr: number;
  nombre: string;
  estado: number;
  asignado: boolean;
}

export interface AsignacionPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first?: boolean;
  last?: boolean;
  menu?: { codm: number; nombre: string };
  rol?: { codr: number; nombre: string };
  login?: string;
}
