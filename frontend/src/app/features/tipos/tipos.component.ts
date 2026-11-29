import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { TipoService } from '../../core/services/tipo';
import { Tipo } from '../../core/models/tipo';

@Component({
  selector: 'tipo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tipos.component.html',
  styleUrl: './tipos.component.css',
})
export class TiposComponent implements OnInit {
  private service = inject(TipoService);
  registros: Tipo[] = [];
  filtrados: Tipo[] = [];
  filtroTexto = '';
  busqueda = '';
  filtroEstado: 'TODOS' | 'ACTIVOS' | 'BAJAS' = 'TODOS';
  paginaActual = 1;
  readonly tamanioPagina = 10;
  cargando = false;
  procesando = false;
  errorMsj = '';
  mensajeExito = '';
  mostrarModalNuevo = false;
  mostrarModalConfirmacion = false;
  esModoEdicion = false;
  seleccionado: Tipo | null = null;
  accionPendiente: 'guardar' | 'baja' | 'habilitar' = 'guardar';
  formulario: Partial<Tipo> = { nombre: '', sw: 0 };

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.errorMsj = '';
    this.service.listarTodos().subscribe({
      next: (datos) => {
        this.registros = datos;
        this.aplicarFiltros();
        this.cargando = false;
      },
      error: () => {
        this.errorMsj = 'No se pudieron cargar los registros. Revise el backend y su sesión.';
        this.cargando = false;
      },
    });
  }

  onEnterFiltro(): void {
    this.busqueda = this.filtroTexto.trim().toLocaleLowerCase();
    this.aplicarFiltros();
  }

  aplicarFiltros(): void {
    this.filtrados = this.registros.filter((a) => {
      const coincide = a.nombre.toLocaleLowerCase().includes(this.busqueda);
      const estado =
        this.filtroEstado === 'TODOS' ||
        (this.filtroEstado === 'ACTIVOS' && a.estado === 1) ||
        (this.filtroEstado === 'BAJAS' && a.estado === 0);
      return coincide && estado;
    });
    this.paginaActual = 1;
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.filtrados.length / this.tamanioPagina));
  }
  get paginas(): number[] {
    return Array.from({ length: this.totalPaginas }, (_, i) => i + 1);
  }
  get registrosPaginados(): Tipo[] {
    const inicio = (this.paginaActual - 1) * this.tamanioPagina;
    return this.filtrados.slice(inicio, inicio + this.tamanioPagina);
  }
  cambiarPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas) this.paginaActual = pagina;
  }

  abrirModalNuevo(): void {
    this.esModoEdicion = false;
    this.seleccionado = null;
    this.formulario = { nombre: '', sw: 0 };
    this.errorMsj = '';
    this.mostrarModalNuevo = true;
  }

  abrirModalEditar(registro: Tipo): void {
    this.esModoEdicion = true;
    this.seleccionado = registro;
    this.formulario = { ...registro };
    this.errorMsj = '';
    this.mostrarModalNuevo = true;
  }

  cerrarModalNuevo(): void {
    if (!this.procesando) this.mostrarModalNuevo = false;
  }

  guardarRegistro(): void {
    const nombre = (this.formulario.nombre || '').trim();
    if (!nombre || nombre.length > 40) {
      this.errorMsj = 'El nombre es obligatorio (máximo 40 caracteres).';
      return;
    }
    if (this.formulario.sw !== 0 && this.formulario.sw !== 1) {
      this.errorMsj = 'Seleccione si requiere documento.';
      return;
    }
    this.formulario.nombre = nombre;
    this.accionPendiente = 'guardar';
    this.mostrarModalConfirmacion = true;
  }

  confirmarCambioEstado(registro: Tipo, accion: 'baja' | 'habilitar'): void {
    this.seleccionado = registro;
    this.accionPendiente = accion;
    this.mostrarModalConfirmacion = true;
  }

  cerrarModalConfirmacion(): void {
    if (!this.procesando) this.mostrarModalConfirmacion = false;
  }

  ejecutarConfirmacion(): void {
    if (this.procesando) return;
    this.procesando = true;
    this.errorMsj = '';
    const operacion: Observable<unknown> =
      this.accionPendiente === 'guardar'
        ? this.esModoEdicion && this.seleccionado
          ? this.service.actualizar(this.seleccionado.codtipo, this.formulario)
          : this.service.guardar(this.formulario)
        : this.accionPendiente === 'baja'
          ? this.service.eliminar(this.seleccionado!.codtipo)
          : this.service.habilitar(this.seleccionado!.codtipo);
    operacion.subscribe({
      next: () => {
        this.procesando = false;
        this.mostrarModalConfirmacion = false;
        this.mostrarModalNuevo = false;
        this.mensajeExito = 'Operación realizada correctamente.';
        this.cargar();
      },
      error: () => {
        this.procesando = false;
        this.mostrarModalConfirmacion = false;
        this.errorMsj = 'No se pudo completar la operación. Revise los datos y permisos.';
      },
    });
  }
}
