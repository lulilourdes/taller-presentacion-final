import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { finalize } from 'rxjs/operators';

import {
  FiltrosCatalogo,
  OpcionCatalogo,
  TextoCatalogo,
} from '../../core/models/catalogo';
import { CatalogoService } from '../../core/services/catalogo';
import { NotificacionService } from '../../core/services/notificacion';
import { mensajeHttp } from '../../core/utils/http-error';

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './catalogo.html',
  styleUrl: './catalogo.css',
})
export class Catalogo implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly notificacion = inject(NotificacionService);
  private readonly sanitizer = inject(DomSanitizer);

  textos: TextoCatalogo[] = [];
  areas: OpcionCatalogo[] = [];
  editoriales: OpcionCatalogo[] = [];
  tipos: OpcionCatalogo[] = [];

  busqueda = '';
  filtroArea = 0;
  filtroEditorial = 0;
  filtroTipo = 0;
  pagina = 0;
  totalPages = 1;
  totalElements = 0;
  cargando = false;

  modalDetalle = false;
  seleccionado: TextoCatalogo | null = null;
  pdfUrl: SafeResourceUrl | null = null;
  cargandoPdf = false;
  private pdfObjectUrl: string | null = null;

  ngOnInit(): void {
    this.cargarFiltros();
    this.buscar();
  }

  cargarFiltros(): void {
    this.catalogoService.filtros().subscribe({
      next: (filtros: FiltrosCatalogo) => {
        this.areas = filtros.areas;
        this.editoriales = filtros.editoriales;
        this.tipos = filtros.tipos;
      },
      error: () => {
        this.areas = [];
        this.editoriales = [];
        this.tipos = [];
      },
    });
  }

  buscar(): void {
    this.pagina = 0;
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.catalogoService
      .buscar({
        busqueda: this.busqueda.trim(),
        area: this.filtroArea,
        editorial: this.filtroEditorial,
        tipo: this.filtroTipo,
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
          this.notificacion.error(mensajeHttp(error, 'No se pudo cargar el catálogo.'));
        },
      });
  }

  aplicarFiltros(): void {
    this.pagina = 0;
    this.cargar();
  }

  get paginas(): number[] {
    return Array.from({ length: this.totalPages }, (_, indice) => indice);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPages || pagina === this.pagina) return;
    this.pagina = pagina;
    this.cargar();
  }

  autoresTexto(texto: TextoCatalogo): string {
    return texto.autores.length ? texto.autores.map((a) => a.nombre).join(', ') : 'Sin autores';
  }

  anio(texto: TextoCatalogo): string {
    return texto.fechapub ? texto.fechapub.substring(0, 4) : '—';
  }

  verDetalle(texto: TextoCatalogo): void {
    this.catalogoService.obtener(texto.codt).subscribe({
      next: (detalle) => {
        this.seleccionado = detalle;
        this.modalDetalle = true;
        this.cargarPdf(detalle.codt);
      },
      error: (error) => {
        this.notificacion.error(mensajeHttp(error, 'No se pudo abrir el ejemplar digital.'));
      },
    });
  }

  private cargarPdf(codt: number): void {
    this.liberarPdf();
    this.cargandoPdf = true;
    this.catalogoService
      .descargarDocumento(codt)
      .pipe(finalize(() => (this.cargandoPdf = false)))
      .subscribe({
        next: (blob) => {
          this.pdfObjectUrl = URL.createObjectURL(blob);
          this.pdfUrl = this.sanitizer.bypassSecurityTrustResourceUrl(this.pdfObjectUrl);
        },
        error: (error) => {
          this.pdfUrl = null;
          this.notificacion.error(
            mensajeHttp(error, 'No se pudo cargar la vista previa del PDF.'),
          );
        },
      });
  }

  cerrarDetalle(): void {
    this.modalDetalle = false;
    this.seleccionado = null;
    this.liberarPdf();
  }

  abrirEnNuevaPestania(): void {
    if (!this.seleccionado) return;
    window.open(this.catalogoService.documentoUrl(this.seleccionado.codt), '_blank');
  }

  private liberarPdf(): void {
    if (this.pdfObjectUrl) {
      URL.revokeObjectURL(this.pdfObjectUrl);
      this.pdfObjectUrl = null;
    }
    this.pdfUrl = null;
  }
}
