import { Proceso } from './proceso';

export interface Menu {
  codm: number;
  nombre: string;
  estado: number;
  procesos?: Proceso[];
}
