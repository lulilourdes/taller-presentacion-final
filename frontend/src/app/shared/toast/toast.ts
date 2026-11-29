import { Component, inject } from '@angular/core';
import { NotificacionService } from '../../core/services/notificacion';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  templateUrl: './toast.html',
  styleUrl: './toast.css',
})
export class ToastContainerComponent {
  readonly notificaciones = inject(NotificacionService);

  icono(tipo: string): string {
    switch (tipo) {
      case 'success':
        return '✅';
      case 'danger':
        return '⛔';
      case 'warning':
        return '⚠️';
      default:
        return 'ℹ️';
    }
  }
}
