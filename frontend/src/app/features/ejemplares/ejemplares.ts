import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Ejemplar, EjemplarFormulario } from '../../core/models/ejemplar';
import { PersonaResponse } from '../../core/models/persona';
import { Texto } from '../../core/models/texto';
import { EjemplarService } from '../../core/services/ejemplar';
import { NotificacionService } from '../../core/services/notificacion';
import { PersonaService } from '../../core/services/personaservice';
import { TextoService } from '../../core/services/texto';
import { mensajeHttp } from '../../core/utils/http-error';

type AccionEjemplar = 'crear' | 'renombrar' | 'baja' | 'habilitar';

@Component({
  selector: 'app-ejemplares',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './ejemplares.html',
  styleUrl: './ejemplares.css',
})
export class Ejemplares implements OnInit {
  private readonly textoService = inject(TextoService);
  private readonly ejemplarService = inject(EjemplarService);
  private readonly personaService = inject(PersonaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  textoSeleccionado: Texto | null = null;
  personas: PersonaResponse[] = [];

  textos: Texto[] = [];
  filtroTexto = '';
  paginaTextos = 0;
  totalPagesTextos = 1;
  totalTextos = 0;
  cargandoTextos = false;
  modalTextos = false;

  ejemplares: Ejemplar[] = [];
  filtroEstado: number | null = null;
  paginaEjemplares = 0;
  readonly tamanioPagina = 10;
  cargandoEjemplares = false;

  modalEjemplarFormulario = false;
  modalConfirmacion = false;
  accionEjemplar: AccionEjemplar = 'crear';
  ejemplarEditando: Ejemplar | null = null;
  ejemplarForm: EjemplarFormulario = { codinv: null, perResp: null };
  nuevoCodinv: number | null = null;
  perAnula: number | null = null;
  procesando = false;

  ngOnInit(): void {
    this.cargarPersonas();
    this.route.queryParamMap.subscribe((params) => {
      const codt = Number(params.get('codt'));
      if (codt) this.cargarTexto(codt);
    });
  }

  cargarPersonas(): void {
    this.personaService.listarTodas().subscribe({
      next: (personas) => {
        this.personas = personas.filter(
          (persona) => persona.estado === 1 && /^[Aa]$/.test(persona.tipoper ?? ''),
        );
      },
      error: () => {
        this.personas = [];
      },
    });
  }

  cargarTexto(codt: number): void {
    this.textoService.obtener(codt).subscribe({
      next: (texto) => {
        this.textoSeleccionado = texto;
        this.filtroEstado = null;
        this.paginaEjemplares = 0;
        this.cargarEjemplares();
      },
      error: (error) => {
        this.notificacion.error(mensajeHttp(error, 'No se pudo cargar el texto seleccionado.'));
      },
    });
  }

  abrirSelectorTextos(): void {
    this.filtroTexto = '';
    this.paginaTextos = 0;
    this.modalTextos = true;
    this.cargarTextos();
  }

  cerrarSelectorTextos(): void {
    this.modalTextos = false;
  }

  cargarTextos(): void {
    this.cargandoTextos = true;
    this.textoService
      .buscar({
        busqueda: this.filtroTexto.trim(),
        estado: 1,
        pagina: this.paginaTextos,
      })
      .pipe(finalize(() => (this.cargandoTextos = false)))
      .subscribe({
        next: (pagina) => {
          this.textos = pagina.content;
          this.totalPagesTextos = Math.max(1, pagina.totalPages);
          this.totalTextos = pagina.totalElements;
        },
        error: (error) => {
          this.textos = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los textos.'));
        },
      });
  }

  buscarTextos(): void {
    this.paginaTextos = 0;
    this.cargarTextos();
  }

  cambiarPaginaTextos(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPagesTextos) return;
    this.paginaTextos = pagina;
    this.cargarTextos();
  }

  get paginasTextos(): number[] {
    return Array.from({ length: this.totalPagesTextos }, (_, indice) => indice);
  }

  seleccionarTexto(texto: Texto): void {
    this.textoSeleccionado = texto;
    this.modalTextos = false;
    this.filtroEstado = null;
    this.paginaEjemplares = 0;
    this.cargarEjemplares();
  }

  cargarEjemplares(): void {
    if (!this.textoSeleccionado) return;
    this.cargandoEjemplares = true;
    this.ejemplarService
      .listar(this.textoSeleccionado.codt, this.filtroEstado)
      .pipe(finalize(() => (this.cargandoEjemplares = false)))
      .subscribe({
        next: (ejemplares) => {
          this.ejemplares = ejemplares;
          this.paginaEjemplares = 0;
        },
        error: (error) => {
          this.ejemplares = [];
          this.notificacion.error(mensajeHttp(error, 'No se pudieron cargar los ejemplares.'));
        },
      });
  }

  aplicarFiltroEstado(): void {
    this.paginaEjemplares = 0;
    this.cargarEjemplares();
  }

  get ejemplaresPagina(): Ejemplar[] {
    const inicio = this.paginaEjemplares * this.tamanioPagina;
    return this.ejemplares.slice(inicio, inicio + this.tamanioPagina);
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.ejemplares.length / this.tamanioPagina));
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPaginas }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginas) this.paginaEjemplares = pagina;
  }

  nombrePersona(codper: number): string {
    const persona = this.personas.find((item) => item.codper === codper);
    if (!persona) return `#${codper}`;
    return [persona.nombre, persona.ap, persona.am].filter(Boolean).join(' ');
  }

  abrirNuevoEjemplar(): void {
    if (!this.textoSeleccionado) return;
    this.accionEjemplar = 'crear';
    this.ejemplarEditando = null;
    this.nuevoCodinv = null;
    this.ejemplarForm = { codinv: null, perResp: this.personas[0]?.codper ?? null };
    this.modalEjemplarFormulario = true;
  }

  abrirRenombrar(ejemplar: Ejemplar): void {
    this.accionEjemplar = 'renombrar';
    this.ejemplarEditando = ejemplar;
    this.nuevoCodinv = ejemplar.codinv;
    this.modalEjemplarFormulario = true;
  }

  cerrarFormularioEjemplar(): void {
    if (this.procesando) return;
    this.modalEjemplarFormulario = false;
    this.ejemplarEditando = null;
  }

  guardarEjemplar(): void {
    if (!this.textoSeleccionado) return;

    if (this.accionEjemplar === 'crear') {
      if (!this.ejemplarForm.codinv || this.ejemplarForm.codinv <= 0) {
        this.notificacion.error('Ingrese un número de inventario válido.');
        return;
      }
      if (!this.ejemplarForm.perResp) {
        this.notificacion.error('Seleccione la persona responsable del ejemplar.');
        return;
      }
      this.procesando = true;
      this.ejemplarService
        .guardar(this.textoSeleccionado.codt, this.ejemplarForm)
        .pipe(finalize(() => (this.procesando = false)))
        .subscribe({
          next: () => {
            this.modalEjemplarFormulario = false;
            this.notificacion.exito('Ejemplar registrado correctamente.');
            this.cargarEjemplares();
          },
          error: (error) => {
            this.notificacion.error(mensajeHttp(error, 'No se pudo registrar el ejemplar.'));
          },
        });
      return;
    }

    if (!this.ejemplarEditando) return;
    if (!this.nuevoCodinv || this.nuevoCodinv <= 0) {
      this.notificacion.error('Ingrese el nuevo número de inventario.');
      return;
    }
    this.procesando = true;
    this.ejemplarService
      .actualizarInventario(this.ejemplarEditando.codinv, this.nuevoCodinv)
      .pipe(finalize(() => (this.procesando = false)))
      .subscribe({
        next: () => {
          this.modalEjemplarFormulario = false;
          this.notificacion.exito('Número de inventario actualizado.');
          this.cargarEjemplares();
        },
        error: (error) => {
          this.notificacion.error(
            mensajeHttp(error, 'No se pudo actualizar el número de inventario.'),
          );
        },
      });
  }

  pedirBaja(ejemplar: Ejemplar): void {
    this.accionEjemplar = 'baja';
    this.ejemplarEditando = ejemplar;
    this.perAnula = this.personas[0]?.codper ?? null;
    this.modalConfirmacion = true;
  }

  pedirHabilitar(ejemplar: Ejemplar): void {
    this.accionEjemplar = 'habilitar';
    this.ejemplarEditando = ejemplar;
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
    this.ejemplarEditando = null;
  }

  ejecutarConfirmacion(): void {
    if (!this.ejemplarEditando || this.procesando) return;
    this.procesando = true;
    const peticion =
      this.accionEjemplar === 'baja'
        ? this.ejemplarService.eliminar(this.ejemplarEditando.codinv, this.perAnula ?? 0)
        : this.ejemplarService.habilitar(this.ejemplarEditando.codinv);

    peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
      next: () => {
        this.modalConfirmacion = false;
        this.ejemplarEditando = null;
        this.notificacion.exito(
          this.accionEjemplar === 'baja'
            ? 'Ejemplar dado de baja correctamente.'
            : 'Ejemplar habilitado correctamente.',
        );
        this.cargarEjemplares();
      },
      error: (error) => {
        this.modalConfirmacion = false;
        this.notificacion.error(mensajeHttp(error, 'No se pudo completar la operación.'));
      },
    });
  }

  irAtextos(): void {
    this.router.navigate(['/textos']);
  }
}
