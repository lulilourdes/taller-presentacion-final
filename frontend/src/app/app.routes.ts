import { Routes } from '@angular/router';

import { AppLayoutComponent } from './layout/app-layout/app-layout';
import { InicioComponent } from './features/inicio/inicio';

export const routes: Routes = [
  {
    path: '',
    component: AppLayoutComponent,
    children: [
      {
        path: '',
        redirectTo: 'inicio',
        pathMatch: 'full',
      },
      {
        path: 'inicio',
        component: InicioComponent,
      },

      {
        path: 'roles',
        loadComponent: () => import('./features/roles/roles').then((m) => m.Roles),
      },
      {
        path: 'menus',
        loadComponent: () => import('./features/menus/menus').then((m) => m.Menus),
      },
      {
        path: 'textos',
        loadComponent: () => import('./features/textos/textos').then((m) => m.Textos),
      },
      {
        path: 'catalogo',
        loadComponent: () => import('./features/catalogo/catalogo').then((m) => m.Catalogo),
      },
      {
        path: 'prestamos',
        loadComponent: () => import('./features/prestamos/prestamos').then((m) => m.Prestamos),
      },
      {
        path: 'devoluciones',
        loadComponent: () =>
          import('./features/devoluciones/devoluciones').then((m) => m.Devoluciones),
      },
      {
        path: 'anulaciones',
        loadComponent: () =>
          import('./features/anulaciones/anulaciones').then((m) => m.Anulaciones),
      },
      {
        path: 'devolucion',
        redirectTo: 'devoluciones',
        pathMatch: 'full',
      },
      {
        path: 'asignar-procesos',
        loadComponent: () =>
          import('./features/asignar-procesos/asignar-procesos').then((m) => m.AsignarProcesos),
      },
      {
        path: 'asignar-menus',
        loadComponent: () =>
          import('./features/asignar-menus/asignar-menus').then((m) => m.AsignarMenus),
      },
      {
        path: 'ejemplares',
        loadComponent: () => import('./features/ejemplares/ejemplares').then((m) => m.Ejemplares),
      },
      {
        path: 'mis-prestamos',
        loadComponent: () =>
          import('./features/mis-prestamos/mis-prestamos').then((m) => m.MisPrestamos),
      },
      {
        path: 'usuarios',
        loadComponent: () => import('./features/usuarios/usuarios').then((m) => m.Usuarios),
      },
      {
        path: 'persona',
        loadComponent: () => import('./features/persona/persona').then((m) => m.Persona),
      },
      // --- NUEVAS RUTAS AÑADIDAS ---
      // --- NUEVAS RUTAS AÑADIDAS ---
      {
        path: 'editorial',
        loadComponent: () =>
          import('./features/editoriales/editoriales.component').then(
            (m) => m.EditorialesComponent,
          ),
      },

      {
        path: 'autor',
        loadComponent: () =>
          import('./features/autores/autores.component').then((m) => m.AutoresComponent),
      },

      {
        path: 'area',
        loadComponent: () => import('./features/area/area').then((m) => m.AreasComponent),
      },
      {
        path: 'tipo',
        loadComponent: () =>
          import('./features/tipos/tipos.component').then((m) => m.TiposComponent),
      },
    ],
  },
  {
    path: '**',
    redirectTo: 'inicio',
  },
];
