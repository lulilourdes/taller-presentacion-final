import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { Autor } from '../../core/models/autor';
import { AutorService } from '../../core/services/autor';

@Component({
  selector: 'autor',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './autores.component.html',
  styleUrl: './autores.component.css',
})
export class AutoresComponent implements OnInit {
  private service = inject(AutorService);
  registros: Autor[] = [];
  filtrados: Autor[] = [];
  filtroTexto = '';
  busqueda = '';
  filtroEstado: 'TODOS' | 'ACTIVOS' | 'BAJAS' = 'TODOS';
  paginaActual = 1;
  readonly tamanioPagina = 15;
  cargando = false;
  procesando = false;
  errorMsj = '';
  mensajeExito = '';
  mostrarModalNuevo = false;
  mostrarModalConfirmacion = false;
  esModoEdicion = false;
  seleccionado: Autor | null = null;
  accionPendiente: 'guardar' | 'baja' | 'habilitar' = 'guardar';
  formulario: Partial<Autor> = { nombre: '', ap: '', am: '', genero: null };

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
      const coincide = [a.nombre, a.ap, a.am].join(' ').toLocaleLowerCase().includes(this.busqueda);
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
  get registrosPaginados(): Autor[] {
    const inicio = (this.paginaActual - 1) * this.tamanioPagina;
    return this.filtrados.slice(inicio, inicio + this.tamanioPagina);
  }
  cambiarPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas) this.paginaActual = pagina;
  }

  abrirModalNuevo(): void {
    this.esModoEdicion = false;
    this.seleccionado = null;
    this.formulario = { nombre: '', ap: '', am: '', genero: null };
    this.errorMsj = '';
    this.mostrarModalNuevo = true;
  }

  abrirModalEditar(registro: Autor): void {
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
    if (!nombre || nombre.length > 60) {
      this.errorMsj = 'El nombre es obligatorio (máximo 60 caracteres).';
      return;
    }
    if (this.formulario.genero && !['M', 'F'].includes(this.formulario.genero)) {
      this.errorMsj = 'Género no válido.';
      return;
    }
    this.formulario.nombre = nombre;
    this.accionPendiente = 'guardar';
    this.mostrarModalConfirmacion = true;
  }

  confirmarCambioEstado(registro: Autor, accion: 'baja' | 'habilitar'): void {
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
          ? this.service.actualizar(this.seleccionado.coda, this.formulario)
          : this.service.guardar(this.formulario)
        : this.accionPendiente === 'baja'
          ? this.service.eliminar(this.seleccionado!.coda)
          : this.service.habilitar(this.seleccionado!.coda);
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

  mostrarModalDetalle = false;
  autorDetalleSeleccionado: Autor | null = null;

  verDetalle(autor: Autor): void {
    this.autorDetalleSeleccionado = autor;
    this.mostrarModalDetalle = true;
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle = false;
    this.autorDetalleSeleccionado = null;
  }

  imprimirAutor(): void {
    if (!this.autorDetalleSeleccionado) return;

    const autor = this.autorDetalleSeleccionado;

    const escapar = (valor: string | null | undefined): string =>
      String(valor ?? '').replace(/[&<>"']/g, (caracter) => {
        const caracteres: Record<string, string> = {
          '&': '&amp;',
          '<': '&lt;',
          '>': '&gt;',
          '"': '&quot;',
          "'": '&#39;',
        };
        return caracteres[caracter];
      });

    const ventana = window.open('', '_blank', 'width=800,height=650');

    if (!ventana) {
      this.errorMsj = 'El navegador bloqueó la ventana de impresión.';
      return;
    }

    ventana.document.write(`
    <!DOCTYPE html>
    <html lang="es">
    <head>
      <meta charset="UTF-8">
      <title>Detalle de Autor</title>
      <style>
        body {
          font-family: Arial, sans-serif;
          margin: 40px;
          color: #222;
        }
        h2 { text-align: center; }
        table {
          width: 100%;
          border-collapse: collapse;
          margin-top: 25px;
        }
        td {
          border: 1px solid #ccc;
          padding: 12px;
        }
        td:first-child {
          font-weight: bold;
          width: 35%;
          background: #f2f2f2;
        }
      </style>
    </head>
    <body>
      <h2>DETALLE DE AUTOR</h2>
      <hr>
      <table>
        <tr><td>Código</td><td>${autor.coda}</td></tr>
        <tr><td>Nombre</td><td>${escapar(autor.nombre)}</td></tr>
        <tr><td>Apellido Paterno</td><td>${escapar(autor.ap)}</td></tr>
        <tr><td>Apellido Materno</td><td>${escapar(autor.am)}</td></tr>
        <tr><td>Género</td><td>${
          autor.genero === 'M' ? 'Masculino' : autor.genero === 'F' ? 'Femenino' : 'No especificado'
        }</td></tr>
        <tr><td>Estado</td><td>${autor.estado === 1 ? 'Activo' : 'Baja'}</td></tr>
      </table>
    </body>
    </html>
  `);

    ventana.document.close();
    ventana.focus();
    ventana.print();
  }
}
