import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';

import { PersonaCreate, PersonaResponse } from '../../core/models/persona';
import { PersonaService } from '../../core/services/personaservice';
import { UsuarioService } from '../../core/services/usuarioservice';

@Component({
  selector: 'app-persona',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './persona.html',
  styleUrl: './persona.css',
})
export class Persona implements OnInit {
  private personaService = inject(PersonaService);
  private fb = inject(FormBuilder);
  private usuarioService = inject(UsuarioService);

  // =========================
  // MODALES
  // =========================

  mostrarModalNuevo = false;
  mostrarModalDetalle = false;
  mostrarModalAcceso = false;
  mostrarModalResultadoAcceso = false;
  mensajeResultadoAcceso = '';
  accesoFueExitoso = false;
  guardandoAcceso = false;
  mostrarModalConfirmacion = false;

  esModoEdicion = false;
  esModificacion = false;

  // =========================
  // PERSONAS SELECCIONADAS
  // =========================

  personaEditandoId: number | null = null;
  personaDetalleSeleccionada: PersonaResponse | null = null;
  personaAccesoSeleccionada: PersonaResponse | null = null;
  personaEstadoSeleccionada: PersonaResponse | null = null;

  accionEstadoTipo: 'baja' | 'habilitar' = 'baja';

  // =========================
  // FORMULARIO ACCESO
  // =========================

  accesoForm: FormGroup = this.fb.group({
    codper: [null],
    login: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(20)]],
    passwd: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(50)]],
    repetirPasswd: ['', [Validators.required]],
  });

  // =========================
  // LISTAS
  // =========================

  personas: PersonaResponse[] = [];
  personasFiltradas: PersonaResponse[] = [];

  // =========================
  // ESTADO
  // =========================

  cargando = false;
  errorMsj = '';

  // =========================
  // FILTROS
  // =========================

  filtroTexto = '';
  filtroTipoPersonal = 'TODOS';
  filtroEstado = 'ACTIVOS';

  // =========================
  // PAGINACIÓN
  // =========================

  paginaActual = 1;
  itemsPorPagina = 10;
  totalPaginas = 1;
  paginas: number[] = [];

  // =========================
  // NUEVA PERSONA
  // =========================

  nuevoTelefonoInput = '';
  fotoSeleccionada: File | null = null;
  vistaPreviaFoto = 'xdefecto.png';

  nuevaPersona: PersonaCreate = {
    nombre: '',
    ap: '',
    am: '',
    genero: 'M',
    tipoper: 'A',
    ci: undefined,
    foto: 'default.png',
    telefonos: [],
  };

  // =========================
  // INICIO
  // =========================

  ngOnInit(): void {
    this.cargarPersonas();
  }

  // =========================
  // CARGAR PERSONAS
  // =========================

  cargarPersonas(): void {
    this.cargando = true;
    this.errorMsj = '';

    this.personaService.listarTodas().subscribe({
      next: (data: PersonaResponse[]) => {
        this.personas = data;
        this.aplicarFiltros();
        this.cargando = false;
      },

      error: (err) => {
        console.error('Error al obtener personas:', err);

        this.errorMsj = err?.error?.message || 'No se pudieron cargar los datos del servidor.';

        this.cargando = false;
      },
    });
  }

  // =========================
  // FILTROS
  // =========================

  onEnterFiltro(): void {
    this.aplicarFiltros();
  }

  aplicarFiltros(): void {
    this.personasFiltradas = this.personas.filter((p) => {
      const nombreCompleto = `${p.ap || ''} ${p.am || ''} ${p.nombre}`.toLowerCase();

      const ciTexto = p.ci !== null && p.ci !== undefined ? p.ci.toString() : '';

      const texto = this.filtroTexto.trim().toLowerCase();

      const cumpleTexto = !texto || nombreCompleto.includes(texto) || ciTexto.includes(texto);

      const cumpleTipo =
        this.filtroTipoPersonal === 'TODOS' || p.tipoper === this.filtroTipoPersonal;

      let cumpleEstado = true;

      if (this.filtroEstado === 'ACTIVOS') {
        cumpleEstado = p.estado === 1;
      }

      if (this.filtroEstado === 'BAJAS') {
        cumpleEstado = p.estado === 0;
      }

      return cumpleTexto && cumpleTipo && cumpleEstado;
    });

    this.paginaActual = 1;
    this.calcularPaginacion();
  }

  // =========================
  // PAGINACIÓN
  // =========================

  calcularPaginacion(): void {
    this.totalPaginas = Math.ceil(this.personasFiltradas.length / this.itemsPorPagina) || 1;

    this.paginas = Array.from({ length: this.totalPaginas }, (_, i) => i + 1);

    if (this.paginaActual > this.totalPaginas) {
      this.paginaActual = 1;
    }
  }

  get personasPaginadas(): PersonaResponse[] {
    const inicio = (this.paginaActual - 1) * this.itemsPorPagina;

    return this.personasFiltradas.slice(inicio, inicio + this.itemsPorPagina);
  }

  cambiarPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas) {
      this.paginaActual = pagina;
    }
  }

  // =========================
  // TELÉFONOS
  // =========================

  agregarTelefono(): void {
    const telefono = this.nuevoTelefonoInput.trim();

    if (!telefono) {
      return;
    }

    if (!this.nuevaPersona.telefonos) {
      this.nuevaPersona.telefonos = [];
    }

    if (!this.nuevaPersona.telefonos.includes(telefono)) {
      this.nuevaPersona.telefonos.push(telefono);

      this.nuevoTelefonoInput = '';
    }
  }

  eliminarTelefono(index: number): void {
    this.nuevaPersona.telefonos?.splice(index, 1);
  }

  // =========================
  // MODAL NUEVO
  // =========================

  abrirModalNuevo(): void {
    this.esModoEdicion = false;
    this.personaEditandoId = null;

    this.nuevaPersona = {
      nombre: '',
      ap: '',
      am: '',
      genero: 'M',
      tipoper: 'A',
      ci: undefined,
      foto: 'default.png',
      telefonos: [],
    };

    this.nuevoTelefonoInput = '';
    this.fotoSeleccionada = null;
    this.vistaPreviaFoto = 'xdefecto.png';

    this.mostrarModalNuevo = true;
  }

  // =========================
  // MODAL EDITAR
  // =========================

  abrirModalEditar(persona: PersonaResponse): void {
    this.esModoEdicion = true;
    this.personaEditandoId = persona.codper;

    this.nuevaPersona = {
      nombre: persona.nombre,
      ap: persona.ap || '',
      am: persona.am || '',
      genero: persona.genero,
      tipoper: persona.tipoper || 'A',
      ci: persona.ci ?? undefined,
      foto: persona.foto || 'xdefecto.png',
      telefonos: persona.telefonos ? [...persona.telefonos] : [],
    };

    this.nuevoTelefonoInput = '';
    this.fotoSeleccionada = null;
    this.vistaPreviaFoto = this.obtenerUrlFoto(persona.foto);

    this.mostrarModalNuevo = true;
  }

  cerrarModalNuevo(): void {
    this.mostrarModalNuevo = false;
  }

  obtenerUrlFoto(foto?: string | null): string {
    if (!foto) return 'xdefecto.png';
    if (foto.startsWith('data:') || foto.startsWith('http') || foto.startsWith('/')) return foto;
    return foto === 'xdefecto.png' ? foto : `http://localhost:8888/${foto.replace(/^\/+/, '')}`;
  }

  alSeleccionarFoto(event: Event): void {
    const input = event.target as HTMLInputElement;
    const archivo = input.files?.[0];
    if (!archivo) return;
    if (!archivo.type.startsWith('image/')) {
      this.errorMsj = 'Selecciona un archivo de imagen válido.';
      input.value = '';
      return;
    }
    this.errorMsj = '';
    this.fotoSeleccionada = archivo;
    const lector = new FileReader();
    lector.onload = () => (this.vistaPreviaFoto = String(lector.result));
    lector.readAsDataURL(archivo);
  }

  // =========================
  // GUARDAR / ACTUALIZAR
  // =========================

  guardarPersona(): void {
    if (!this.nuevaPersona.nombre || !this.nuevaPersona.nombre.trim()) {
      alert('El nombre es obligatorio');
      return;
    }

    this.cargando = true;
    this.errorMsj = '';

    // Se utiliza directamente PersonaCreate
    const persona: PersonaCreate = {
      nombre: this.nuevaPersona.nombre.trim(),
      ap: this.nuevaPersona.ap?.trim() || '',
      am: this.nuevaPersona.am?.trim() || '',
      ci: this.nuevaPersona.ci,
      genero: this.nuevaPersona.genero,
      tipoper: this.nuevaPersona.tipoper,
      foto: this.nuevaPersona.foto || 'xdefecto.png',
      telefonos: this.nuevaPersona.telefonos || [],
    };

    if (this.fotoSeleccionada) {
      this.personaService.subirFoto(this.fotoSeleccionada).subscribe({
        next: (res) => {
          persona.foto = res.foto;
          this.persistirPersona(persona);
        },
        error: (err) => {
          this.cargando = false;
          this.errorMsj =
            err?.error?.error || err?.error?.message || 'No se pudo subir la imagen seleccionada.';
        },
      });
      return;
    }
    // Al editar, omitir foto si no se seleccionó otra para conservar la actual
    // en el backend. En alta se mantiene la foto predeterminada.
    if (this.esModoEdicion && !this.fotoSeleccionada) {
      delete persona.foto;
    }
    this.persistirPersona(persona);
  }

  private persistirPersona(persona: PersonaCreate): void {
    // ACTUALIZAR
    if (this.esModoEdicion && this.personaEditandoId !== null) {
      this.personaService.actualizarPersona(this.personaEditandoId, persona).subscribe({
        next: () => {
          this.cargando = false;

          this.cerrarModalNuevo();

          this.cargarPersonas();
        },

        error: (err) => {
          console.error('Error al actualizar:', err);

          this.cargando = false;

          this.errorMsj = err?.error?.message || 'No se pudo actualizar la persona.';
        },
      });

      return;
    }

    // CREAR
    this.personaService.guardarPersona(persona).subscribe({
      next: () => {
        this.cargando = false;

        this.cerrarModalNuevo();

        this.cargarPersonas();
      },

      error: (err) => {
        console.error('Error al guardar:', err);

        this.cargando = false;

        this.errorMsj = err?.error?.message || 'No se pudo guardar la persona.';
      },
    });
  }

  // =========================
  // CAMBIO DE ESTADO
  // =========================

  confirmarCambioEstado(persona: PersonaResponse, accion: 'baja' | 'habilitar'): void {
    this.personaEstadoSeleccionada = persona;
    this.accionEstadoTipo = accion;

    this.mostrarModalConfirmacion = true;
  }

  cerrarModalConfirmacion(): void {
    this.mostrarModalConfirmacion = false;
    this.personaEstadoSeleccionada = null;
  }

  ejecutarCambioEstado(): void {
    if (!this.personaEstadoSeleccionada) {
      return;
    }

    const persona = this.personaEstadoSeleccionada;

    const estado = this.accionEstadoTipo === 'baja' ? 0 : 1;

    this.cargando = true;

    this.personaService.cambiarEstado(persona.codper, estado).subscribe({
      next: () => {
        this.cargando = false;

        this.cerrarModalConfirmacion();

        this.cargarPersonas();
      },

      error: (err) => {
        console.error('Error al cambiar estado:', err);

        this.cargando = false;

        alert(err?.error?.message || 'No se pudo cambiar el estado.');
      },
    });
  }

  // =========================
  // DETALLE
  // =========================

  verDetalle(persona: PersonaResponse): void {
    this.personaDetalleSeleccionada = persona;

    this.mostrarModalDetalle = true;
  }

  imprimirPersona(): void {
    window.print();
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle = false;

    this.personaDetalleSeleccionada = null;
  }

  // =========================
  // ACCESO
  // =========================

  abrirModalAcceso(persona: PersonaResponse): void {
    this.personaAccesoSeleccionada = persona;
    this.mostrarModalResultadoAcceso = false;
    this.mensajeResultadoAcceso = '';

    // B-4.5 Asignar / B-4.6 Modificar
    this.esModificacion = persona.tieneUsuario === true;

    this.accesoForm.reset({
      codper: persona.codper,
      login: persona.login || '',
      passwd: '',
      repetirPasswd: '',
    });

    if (this.esModificacion) {
      // B-4.6: no permitir modificar el login
      this.accesoForm.get('login')?.disable();
    } else {
      // B-4.5: permitir ingresar un nuevo login
      this.accesoForm.get('login')?.enable();
    }

    this.mostrarModalAcceso = true;
  }

  cerrarModalAcceso(): void {
    this.mostrarModalAcceso = false;
    this.mostrarModalResultadoAcceso = false;
    this.personaAccesoSeleccionada = null;
    this.guardandoAcceso = false;

    this.accesoForm.reset({
      codper: null,
      login: '',
      passwd: '',
      repetirPasswd: '',
    });

    this.accesoForm.get('login')?.enable();

    this.esModificacion = false;
  }

  guardarAcceso(): void {
    if (this.guardandoAcceso || this.accesoForm.invalid) {
      this.accesoForm.markAllAsTouched();
      return;
    }

    const datos = this.accesoForm.getRawValue();

    if (datos.passwd !== datos.repetirPasswd) {
      this.mostrarResultadoAcceso('Las contraseñas no coinciden.', false);
      return;
    }

    if (!this.esModificacion && !datos.codper) {
      this.mostrarResultadoAcceso('No se pudo identificar a la persona seleccionada.', false);
      return;
    }

    this.guardandoAcceso = true;

    if (this.esModificacion) {
      // B-4.6 MODIFICAR ACCESO
      this.usuarioService.modificarAcceso(datos).subscribe({
        next: (res) => {
          this.guardandoAcceso = false;
          this.mostrarResultadoAcceso(res.message || 'Contraseña modificada correctamente.', true);
        },

        error: (err) => {
          this.guardandoAcceso = false;
          this.mostrarResultadoAcceso(
            this.extraerMensajeErrorAcceso(err, 'No se pudo modificar la contraseña.'),
            false,
          );
        },
      });
    } else {
      // B-4.5 ASIGNAR ACCESO
      this.usuarioService.asignarAcceso(datos).subscribe({
        next: (res) => {
          this.guardandoAcceso = false;
          this.mostrarResultadoAcceso(res.message || 'Acceso asignado correctamente.', true);
        },

        error: (err) => {
          this.guardandoAcceso = false;
          this.mostrarResultadoAcceso(
            this.extraerMensajeErrorAcceso(err, 'No se pudo asignar el acceso.'),
            false,
          );
        },
      });
    }
  }

  cerrarResultadoAcceso(): void {
    const fueExitoso = this.accesoFueExitoso;
    this.mostrarModalResultadoAcceso = false;
    if (fueExitoso) {
      this.cerrarModalAcceso();
      this.cargarPersonas();
    }
  }

  private mostrarResultadoAcceso(mensaje: string, exitoso: boolean): void {
    this.mensajeResultadoAcceso = mensaje;
    this.accesoFueExitoso = exitoso;
    this.mostrarModalResultadoAcceso = true;
  }

  private extraerMensajeErrorAcceso(err: any, fallback: string): string {
    if (err?.status === 401 || err?.status === 403) {
      return 'Debe iniciar sesión para gestionar los accesos.';
    }

    const mensaje =
      err?.error?.message || err?.error?.error || err?.error?.[0]?.message || err?.message;

    // Spring Boot devuelve "Forbidden"/"Unauthorized" en crudo; evitamos mostrarlo
    if (!mensaje || mensaje === 'Forbidden' || mensaje === 'Unauthorized') {
      return fallback;
    }

    return mensaje;
  }
}
