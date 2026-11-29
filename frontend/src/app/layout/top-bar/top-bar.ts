import { Component, EventEmitter, Output, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth';
import { AuthResponse } from '../../core/models/auth-response';
import { Rol } from '../../core/models/rol';
import { PersonaService } from '../../core/services/personaservice';
import { PersonaResponse } from '../../core/models/persona';

@Component({
  selector: 'app-top-bar',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './top-bar.html'
})
export class TopBarComponent implements OnInit {

  @Output() menuClick = new EventEmitter<void>();

  public authService = inject(AuthService);
  private personaService = inject(PersonaService);

  // Fecha en texto
  fechaActual = new Date();
  get fechaLiteral(): string {
    return this.fechaActual.toLocaleDateString('es-ES', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric'
    });
  }

  // Estados de modales y formularios
  mostrarUsuario = false;
  mostrarLogin = false;
  mostrarDesconexion = false;

  username = '';
  password = '';
  cargando = false;
  mensajeError = '';

  // Datos del usuario reflejados
  usuarioConectado = false;
  nombreUsuario = 'Invitado';
  fotoUsuario = 'xdefecto.png';
  usernameConectado = '';
  fechaLogin = '';
  misRoles: Rol[] = [];

  ngOnInit(): void {
    // Restaurar datos si ya hay una sesión activa guardada
    const usuarioGuardado = this.authService.usuarioActual();
    if (usuarioGuardado) {
      this.cargarDatosSesion(usuarioGuardado);
    }
  }

  private cargarDatosSesion(datos: AuthResponse): void {
    this.usuarioConectado = true;
    this.nombreUsuario = [datos.nombre, datos.ap, datos.am].filter(Boolean).join(' ') || datos.usuario || datos.username || 'Usuario';
    this.fotoUsuario = this.obtenerUrlFoto(datos.foto);
    this.usernameConectado = datos.login ?? datos.username ?? '';
    this.fechaLogin = datos.fecha ?? '';
    this.misRoles = datos.roles || [];

    // Si el login solo devuelve el usuario, busca sus datos de persona para mostrar nombre y foto.
    const login = datos.login ?? datos.username;
    if (login) {
      this.personaService.listarTodas().subscribe({
        next: (personas: PersonaResponse[]) => {
          const persona = personas.find(p => p.login?.toLowerCase() === login.toLowerCase());
          if (!persona) return;
          this.nombreUsuario = [persona.nombre, persona.ap, persona.am].filter(Boolean).join(' ') || this.nombreUsuario;
          this.fotoUsuario = this.obtenerUrlFoto(persona.foto || datos.foto);
        },
        error: () => {}
      });
    }
  }

  obtenerUrlFoto(foto?: string | null): string {
    if (!foto) return 'xdefecto.png';
    if (foto.startsWith('data:') || foto.startsWith('http') || foto.startsWith('/')) return foto;
    return `http://localhost:8888/${foto.replace(/^\/+/, '')}`;
  }

  // Evento al cambiar la opción del <select> de roles
  onCambiarRol(event: Event): void {
    const selectElement = event.target as HTMLSelectElement;
    const codrSeleccionado = Number(selectElement.value);

    const rolEncontrado = this.misRoles.find(r => r.codr === codrSeleccionado);
    if (rolEncontrado) {
      this.authService.seleccionarRol(rolEncontrado);
    }
  }

  // Métodos de control UI
  abrirMenu(): void {
    this.menuClick.emit();
  }

  abrirUsuario(): void {
    this.mostrarUsuario = true;
  }

  cerrarUsuario(): void {
    this.mostrarUsuario = false;
  }

  abrirLogin(): void {
    this.mostrarUsuario = false;
    this.mostrarLogin = true;
    this.mensajeError = '';
  }

  cerrarLogin(): void {
    this.mostrarLogin = false;
    this.username = '';
    this.password = '';
    this.mensajeError = '';
  }

  iniciarSesion(): void {
    if (!this.username || !this.password) {
      this.mensajeError = 'Debe ingresar usuario y contraseña.';
      return;
    }

    this.cargando = true;
    this.mensajeError = '';

    const datos = {
      username: this.username,
      password: this.password
    };

    this.authService.login(datos).subscribe({
      next: (respuesta: AuthResponse) => {
        this.cargando = false;

        if (respuesta.status) {
          this.cargarDatosSesion(respuesta);
          this.mostrarLogin = false;
          this.username = '';
          this.password = '';
          this.mostrarUsuario = true;
        } else {
          this.mensajeError = respuesta.message || 'Error al iniciar sesión.';
        }
      },
      error: (error) => {
        this.cargando = false;

        if (error.status === 401) {
          this.mensajeError = error.error?.message ?? 'Usuario o contraseña incorrectos.';
        } else if (error.status === 0) {
          this.mensajeError = 'No se pudo conectar con el servidor.';
        } else {
          this.mensajeError = error.error?.message ?? 'Ocurrió un error al iniciar sesión.';
        }
      }
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.usuarioConectado = false;
    this.nombreUsuario = 'Invitado';
    this.fotoUsuario = 'xdefecto.png';
    this.usernameConectado = '';
    this.fechaLogin = '';
    this.misRoles = [];

    this.mostrarUsuario = false;
    this.mostrarDesconexion = true;
  }

  cerrarModalDesconexion(): void {
    this.mostrarDesconexion = false;
  }
}
