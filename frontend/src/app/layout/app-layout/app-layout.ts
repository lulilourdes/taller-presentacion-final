import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { TopBarComponent } from '../top-bar/top-bar';
import { SidebarComponent } from '../sidebar/sidebar';

@Component({
  selector: 'app-app-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    TopBarComponent,
    SidebarComponent
  ],
  templateUrl: './app-layout.html'
})
export class AppLayoutComponent {

  mostrarSidebar = false;

  cambiarSidebar(): void {
    this.mostrarSidebar = !this.mostrarSidebar;
  }

  cerrarSidebar(): void {
    this.mostrarSidebar = false;
  }

}
