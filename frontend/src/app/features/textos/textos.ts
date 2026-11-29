import { CommonModule } from '@angular/common';
import { Component, ElementRef, OnInit, ViewChild, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

import { Area } from '../../core/models/area';
import { Autor } from '../../core/models/autor';
import { Editorial } from '../../core/models/editorial';
import { Ejemplar, EjemplarFormulario } from '../../core/models/ejemplar';
import { PersonaResponse } from '../../core/models/persona';
import { Texto, TextoFormulario } from '../../core/models/texto';
import { Tipo } from '../../core/models/tipo';
import { AreaService } from '../../core/services/area';
import { AutorService } from '../../core/services/autor';
import { EditorialService } from '../../core/services/editorial';
import { EjemplarService } from '../../core/services/ejemplar';
import { NotificacionService } from '../../core/services/notificacion';
import { PersonaService } from '../../core/services/personaservice';
import { TextoService } from '../../core/services/texto';
import { TipoService } from '../../core/services/tipo';
import { mensajeHttp } from '../../core/utils/http-error';

type AccionTexto = 'guardar' | 'baja' | 'habilitar';
type AccionEjemplar = 'crear' | 'renombrar' | 'baja' | 'habilitar';

@Component({
  selector: 'app-textos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './textos.html',
  styleUrl: './textos.css',
})
export class Textos implements OnInit {
  private readonly textoService = inject(TextoService);
  private readonly areaService = inject(AreaService);
  private readonly editorialService = inject(EditorialService);
  private readonly tipoService = inject(TipoService);
  private readonly autorService = inject(AutorService);
  private readonly ejemplarService = inject(EjemplarService);
  private readonly personaService = inject(PersonaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  @ViewChild('archivoInput') archivoInput?: ElementRef<HTMLInputElement>;

  textos: Texto[] = [];
  areas: Area[] = [];
  editoriales: Editorial[] = [];
  tipos: Tipo[] = [];
  autores: Autor[] = [];
  personasAdmin: PersonaResponse[] = [];

  cargando = false;
  procesando = false;
  errorFormulario = '';

  filtroTexto = '';
  busqueda = '';
  filtroArea = 0;
  filtroEditorial = 0;
  filtroTipo = 0;
  filtroEstado = -1;
  pagina = 0;
  totalPages = 1;
  totalElements = 0;
  readonly tamanioPagina = 15;

  modalFormulario = false;
  modalConfirmacion = false;
  modalDetalle = false;
  modalEjemplares = false;
  modalEjemplarFormulario = false;
  modalEjemplarConfirmacion = false;

  esEdicion = false;
  textoSeleccionado: Texto | null = null;
  codtipoOriginal: number | null = null;
  accionPendiente: AccionTexto = 'guardar';

  formulario: TextoFormulario = this.formularioVacio();
  autoresSeleccionados: number[] = [];
  archivoPdf: File | null = null;
  nombreArchivo = '';

  textoEjemplares: Texto | null = null;
  ejemplares: Ejemplar[] = [];
  ejemplaresFiltroEstado: number | null = null;
  paginaEjemplares = 0;
  readonly tamanioPaginaEjemplares = 10;
  cargandoEjemplares = false;
  ejemplarEditando: Ejemplar | null = null;
  ejemplarForm: EjemplarFormulario = { codinv: null, perResp: null };
  nuevoCodinv: number | null = null;
  perAnula: number | null = null;
  accionEjemplar: AccionEjemplar = 'crear';

  ngOnInit(): void {
    this.cargarCatalogos();
    this.cargarTextos();
  }

  cargarCatalogos(): void {
    forkJoin({
      areas: this.areaService.listarActivos().pipe(catchError(() => of([] as Area[]))),
      editoriales: this.editorialService
        .listarActivos()
        .pipe(catchError(() => of([] as Editorial[]))),
      tipos: this.tipoService.listarActivos().pipe(catchError(() => of([] as Tipo[]))),
      autores: this.autorService.listarActivos().pipe(catchError(() => of([] as Autor[]))),
      personas: this.personaService.listarTodas().pipe(catchError(() => of([] as PersonaResponse[]))),
    }).subscribe({
      next: (datos) => {
        this.areas = datos.areas;
        this.editoriales = datos.editoriales;
        this.tipos = datos.tipos;
        this.autores = datos.autores;
        this.personasAdmin = datos.personas.filter(
          (p) => p.estado === 1 && (p.tipoper === 'A' || p.tipoper === 'a'),
        );
      },
    });
  }

  cargarTextos(): void {
    this.cargando = true;
    this.textoService
      .buscar({
        busqueda: this.busqueda,
        area: this.filtroArea,
        editorial: this.filtroEditorial,
        tipo: this.filtroTipo,
        estado: this.filtroEstado,
        pagina: this.pagina,
      })
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: (pagina) => {
          this.textos = pagina.content;
          this.totalPages = Math.max(1, pagina.totalPages);
          this.totalElements = pagina.totalElements;
        },
        error: (error) => {
          this.textos = [];
          this.totalPages = 1;
          this.totalElements = 0;
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los textos. Verifique su sesión.'),
          );
        },
      });
  }

  buscar(): void {
    this.busqueda = this.filtroTexto.trim();
    this.pagina = 0;
    this.cargarTextos();
  }

  aplicarFiltros(): void {
    this.pagina = 0;
    this.cargarTextos();
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPages }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPages || pagina === this.pagina) return;
    this.pagina = pagina;
    this.cargarTextos();
  }

  get tipoSeleccionado(): Tipo | undefined {
    return this.tipos.find((tipo) => tipo.codtipo === this.formulario.codtipo);
  }

  get requierePdf(): boolean {
    return this.tipoSeleccionado?.sw === 1;
  }

  get tienePdf(): boolean {
    return !!this.textoSeleccionado?.docum;
  }

  autoresDelTexto(texto: Texto): string {
    const nombres = (texto.autoresCodigos ?? [])
      .map((coda) => this.nombreAutor(coda))
      .filter((nombre) => !!nombre);
    return nombres.length ? nombres.join(', ') : '—';
  }

  nombreAutor(coda: number): string {
    const autor = this.autores.find((a) => a.coda === coda);
    if (!autor) return '';
    return [autor.nombre, autor.ap, autor.am].filter((parte) => !!parte).join(' ');
  }

  nombrePersona(codper: number): string {
    const persona = this.personasAdmin.find((p) => p.codper === codper);
    if (!persona) return `#${codper}`;
    return [persona.nombre, persona.ap, persona.am].filter((parte) => !!parte).join(' ');
  }

  abrirNuevo(): void {
    this.esEdicion = false;
    this.textoSeleccionado = null;
    this.codtipoOriginal = null;
    this.formulario = this.formularioVacio();
    this.autoresSeleccionados = [];
    this.archivoPdf = null;
    this.nombreArchivo = '';
    this.errorFormulario = '';
    this.modalFormulario = true;
  }

  abrirEditar(texto: Texto): void {
    this.esEdicion = true;
    this.textoSeleccionado = texto;
    this.codtipoOriginal = texto.codtipo ?? texto.tipo?.codtipo ?? null;
    this.formulario = {
      titulo: texto.titulo,
      resumen: texto.resumen ?? '',
      isbn: texto.isbn ?? '',
      edicion: texto.edicion ?? null,
      fechapub: texto.fechapub ?? null,
      area: texto.area ? { coda: texto.area.coda } : null,
      editorial: texto.editorial ? { code: texto.editorial.code } : null,
      codtipo: texto.codtipo ?? texto.tipo?.codtipo ?? null,
      autoresCodigos: [...(texto.autoresCodigos ?? [])],
    };
    this.autoresSeleccionados = [...(texto.autoresCodigos ?? [])];
    this.archivoPdf = null;
    this.nombreArchivo = '';
    this.errorFormulario = '';
    this.modalFormulario = true;
  }

  cerrarFormulario(): void {
    if (this.procesando) return;
    this.modalFormulario = false;
    this.errorFormulario = '';
  }

  setArea(coda: number | null): void {
    this.formulario.area = coda ? { coda: Number(coda) } : null;
  }

  setEditorial(code: number | null): void {
    this.formulario.editorial = code ? { code: Number(code) } : null;
  }

  toggleAutor(coda: number, event: Event): void {
    const marcado = (event.target as HTMLInputElement).checked;
    if (marcado) {
      if (!this.autoresSeleccionados.includes(coda)) this.autoresSeleccionados.push(coda);
    } else {
      this.autoresSeleccionados = this.autoresSeleccionados.filter((item) => item !== coda);
    }
  }

  seleccionarArchivo(event: Event): void {
    const input = event.target as HTMLInputElement;
    const archivo = input.files?.[0] ?? null;
    if (!archivo) {
      this.archivoPdf = null;
      this.nombreArchivo = '';
      return;
    }
    if (archivo.type !== 'application/pdf') {
      this.notificacion.error('Seleccione un archivo PDF válido.');
      input.value = '';
      return;
    }
    if (archivo.size > 1024 * 1024) {
      this.notificacion.error('El PDF no debe superar 1 MB.');
      input.value = '';
      return;
    }
    this.archivoPdf = archivo;
    this.nombreArchivo = archivo.name;
  }

  quitarArchivo(): void {
    this.archivoPdf = null;
    this.nombreArchivo = '';
    if (this.archivoInput) this.archivoInput.nativeElement.value = '';
  }

  guardar(): void {
    const error = this.validarFormulario();
    if (error) {
      this.errorFormulario = error;
      return;
    }
    this.errorFormulario = '';
    this.formulario.autoresCodigos = [...this.autoresSeleccionados];
    this.accionPendiente = 'guardar';
    this.modalConfirmacion = true;
  }

  pedirBaja(texto: Texto): void {
    this.textoSeleccionado = texto;
    this.accionPendiente = 'baja';
    this.modalConfirmacion = true;
  }

  pedirHabilitar(texto: Texto): void {
    this.textoSeleccionado = texto;
    this.accionPendiente = 'habilitar';
    this.modalConfirmacion = true;
  }

  cerrarConfirmacion(): void {
    if (this.procesando) return;
    this.modalConfirmacion = false;
  }

  ejecutarConfirmacion(): void {
    if (this.procesando) return;
    this.procesando = true;
    this.errorFormulario = '';

    if (this.accionPendiente === 'guardar') {
      const peticion =
        this.esEdicion && this.textoSeleccionado
          ? this.textoService.actualizarCompleto(
              this.textoSeleccionado.codt,
              this.formulario,
              this.archivoPdf,
            )
          : this.textoService.guardarCompleto(this.formulario, this.archivoPdf);
      peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
        next: () => {
          this.modalConfirmacion = false;
          this.modalFormulario = false;
          this.notificacion.exito(
            this.esEdicion ? 'Texto actualizado correctamente.' : 'Texto registrado correctamente.',
          );
          this.cargarTextos();
        },
        error: (error) => {
          this.modalConfirmacion = false;
          this.errorFormulario = mensajeHttp(error, 'No se pudo guardar el texto.');
          this.notificacion.error(this.errorFormulario);
        },
      });
      return;
    }

    const texto = this.textoSeleccionado;
    if (!texto) {
      this.procesando = false;
      return;
    }
    const peticion =
      this.accionPendiente === 'baja'
        ? this.textoService.eliminar(texto.codt)
        : this.textoService.habilitar(texto.codt);

    peticion.pipe(finalize(() => (this.procesando = false))).subscribe({
      next: () => {
        this.modalConfirmacion = false;
        this.notificacion.exito(
          this.accionPendiente === 'baja'
            ? 'Texto dado de baja correctamente.'
            : 'Texto habilitado correctamente.',
        );
        this.cargarTextos();
      },
      error: (error) => {
        this.modalConfirmacion = false;
        this.notificacion.error(mensajeHttp(error, 'No se pudo cambiar el estado del texto.'));
      },
    });
  }

  verDetalle(texto: Texto): void {
    this.textoSeleccionado = texto;
    this.modalDetalle = true;
  }

  cerrarDetalle(): void {
    this.modalDetalle = false;
  }

  abrirPdf(texto: Texto): void {
    if (!texto.docum) {
      this.notificacion.advertencia('Este texto no tiene un PDF cargado.');
      return;
    }
    this.textoService.descargarDocumento(texto.codt).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        window.setTimeout(() => URL.revokeObjectURL(url), 60000);
      },
      error: (error) => {
        this.notificacion.error(mensajeHttp(error, 'No se pudo abrir el PDF del texto.'));
      },
    });
  }

  // ===================== B-11: EJEMPLARES =====================

  abrirEjemplares(texto: Texto): void {
    this.router.navigate(['/ejemplares'], { queryParams: { codt: texto.codt } });
  }

  cerrarEjemplares(): void {
    this.modalEjemplares = false;
    this.modalEjemplarFormulario = false;
    this.modalEjemplarConfirmacion = false;
    this.ejemplares = [];
    this.textoEjemplares = null;
  }

  cargarEjemplares(): void {
    if (!this.textoEjemplares) return;
    this.cargandoEjemplares = true;
    this.ejemplarService
      .listar(this.textoEjemplares.codt, this.ejemplaresFiltroEstado)
      .pipe(finalize(() => (this.cargandoEjemplares = false)))
      .subscribe({
        next: (ejemplares) => (this.ejemplares = ejemplares),
        error: (error) => {
          this.ejemplares = [];
          this.notificacion.error(
            mensajeHttp(error, 'No se pudieron cargar los ejemplares del texto.'),
          );
        },
      });
  }

  get ejemplaresPagina(): Ejemplar[] {
    const inicio = this.paginaEjemplares * this.tamanioPaginaEjemplares;
    return this.ejemplares.slice(inicio, inicio + this.tamanioPaginaEjemplares);
  }

  get totalPaginasEjemplares(): number {
    return Math.max(1, Math.ceil(this.ejemplares.length / this.tamanioPaginaEjemplares));
  }

  get paginasEjemplares(): number[] {
    return Array.from({ length: this.totalPaginasEjemplares }, (_, indice) => indice);
  }

  cambiarPaginaEjemplares(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasEjemplares) {
      this.paginaEjemplares = pagina;
    }
  }

  abrirNuevoEjemplar(): void {
    this.ejemplarEditando = null;
    this.nuevoCodinv = null;
    this.ejemplarForm = {
      codinv: null,
      perResp: this.personasAdmin[0]?.codper ?? null,
    };
    this.accionEjemplar = 'crear';
    this.modalEjemplarFormulario = true;
  }

  abrirRenombrarEjemplar(ejemplar: Ejemplar): void {
    this.ejemplarEditando = ejemplar;
    this.nuevoCodinv = ejemplar.codinv;
    this.ejemplarForm = {
      codinv: ejemplar.codinv,
      perResp: ejemplar.perResp,
    };
    this.accionEjemplar = 'renombrar';
    this.modalEjemplarFormulario = true;
  }

  cerrarEjemplarFormulario(): void {
    this.modalEjemplarFormulario = false;
    this.ejemplarEditando = null;
  }

  guardarEjemplar(): void {
    if (!this.textoEjemplares) return;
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
        .guardar(this.textoEjemplares.codt, this.ejemplarForm)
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

    if (!this.ejemplarEditando || !this.nuevoCodinv || this.nuevoCodinv <= 0) {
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
            mensajeHttp(error, 'No se pudo modificar el número de inventario.'),
          );
        },
      });
  }

  pedirBajaEjemplar(ejemplar: Ejemplar): void {
    this.ejemplarEditando = ejemplar;
    this.perAnula = this.personasAdmin[0]?.codper ?? null;
    this.accionEjemplar = 'baja';
    this.modalEjemplarConfirmacion = true;
  }

  pedirHabilitarEjemplar(ejemplar: Ejemplar): void {
    this.ejemplarEditando = ejemplar;
    this.accionEjemplar = 'habilitar';
    this.modalEjemplarConfirmacion = true;
  }

  cerrarEjemplarConfirmacion(): void {
    if (this.procesando) return;
    this.modalEjemplarConfirmacion = false;
  }

  ejecutarConfirmacionEjemplar(): void {
    if (!this.ejemplarEditando || this.procesando) return;
    this.procesando = true;
    if (this.accionEjemplar === 'baja') {
      if (!this.perAnula) {
        this.procesando = false;
        this.notificacion.error('Seleccione la persona que anula el ejemplar.');
        return;
      }
      this.ejemplarService
        .eliminar(this.ejemplarEditando.codinv, this.perAnula)
        .pipe(finalize(() => (this.procesando = false)))
        .subscribe({
          next: () => {
            this.modalEjemplarConfirmacion = false;
            this.notificacion.exito('Ejemplar dado de baja correctamente.');
            this.cargarEjemplares();
          },
          error: (error) => {
            this.modalEjemplarConfirmacion = false;
            this.notificacion.error(mensajeHttp(error, 'No se pudo dar de baja el ejemplar.'));
          },
        });
      return;
    }
    this.ejemplarService
      .habilitar(this.ejemplarEditando.codinv)
      .pipe(finalize(() => (this.procesando = false)))
      .subscribe({
        next: () => {
          this.modalEjemplarConfirmacion = false;
          this.notificacion.exito('Ejemplar habilitado correctamente.');
          this.cargarEjemplares();
        },
        error: (error) => {
          this.modalEjemplarConfirmacion = false;
          this.notificacion.error(mensajeHttp(error, 'No se pudo habilitar el ejemplar.'));
        },
      });
  }

  private validarFormulario(): string | null {
    if (!this.formulario.titulo?.trim()) return 'El título es obligatorio.';
    if (this.formulario.titulo.trim().length > 150) return 'El título no debe superar 150 caracteres.';
    if (!this.formulario.area) return 'Seleccione un área.';
    if (!this.formulario.editorial) return 'Seleccione una editorial.';
    if (!this.formulario.codtipo) return 'Seleccione un tipo de texto.';
    if (this.formulario.resumen && this.formulario.resumen.length > 1000) {
      return 'El resumen no debe superar 1000 caracteres.';
    }
    if (this.formulario.isbn && this.formulario.isbn.length > 20) {
      return 'El ISBN no debe superar 20 caracteres.';
    }
    if (this.formulario.edicion !== null && this.formulario.edicion !== undefined) {
      if (Number(this.formulario.edicion) <= 0) return 'La edición debe ser mayor que cero.';
    }
    if (this.requierePdf) {
      if (!this.esEdicion && !this.archivoPdf) {
        return 'Seleccione el PDF del texto digital.';
      }
      if (this.esEdicion && !this.tienePdf && !this.archivoPdf) {
        return 'Seleccione el PDF del texto digital.';
      }
      if (
        this.esEdicion &&
        this.tienePdf &&
        !this.archivoPdf &&
        this.formulario.codtipo !== this.codtipoOriginal
      ) {
        return 'Al cambiar el tipo digital debe adjuntar el nuevo PDF.';
      }
    }
    return null;
  }

  private formularioVacio(): TextoFormulario {
    return {
      titulo: '',
      resumen: '',
      isbn: '',
      edicion: null,
      fechapub: null,
      area: null,
      editorial: null,
      codtipo: null,
      autoresCodigos: [],
    };
  }
}
