import { Rol } from './rol';
import { Menu } from './menu';

export interface AuthResponse {
  login?: string;
  username?: string;
  message: string;
  token?: string;
  status: boolean;
  usuario?: string;
  nombre?: string;
  ap?: string | null;
  am?: string | null;
  foto?: string | null;
  fecha?: string;
  roles?: Rol[];
  menus?: Menu[];
}
