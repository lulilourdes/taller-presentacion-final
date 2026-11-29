import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth'; // Asegúrate que la ruta al archivo sea /auth sin .service si tu archivo se llama auth.ts

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html'
})
export class SidebarComponent {

  public authService = inject(AuthService);

  get menus(): any[] {
    // Agregamos () para ejecutar la Signal y tipamos como array genérico
    const menus = (this.authService.menusActuales() as any[]) || [];
    // En el login los menus pueden venir sin procesos; se normaliza para que
    // el @for del template no reciba null mientras llega /api/menus/rol/{codr}.
    return menus.map((menu) => ({ ...menu, procesos: menu.procesos ?? [] }));
  }
}
