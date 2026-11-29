import { Menu } from './menu';

export interface Rol {
  codr: number;
  nombre: string;
  estado: number;
  menus?: Menu[];
}
