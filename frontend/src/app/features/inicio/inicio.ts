
import { Component } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [RouterLink, DatePipe],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class InicioComponent {

  fechaActual = new Date();

  modulos = [
    {
      titulo: 'Gestión de Textos',
      descripcion: 'Registra, consulta y organiza el material bibliográfico.',
      icono: 'bi-book-half',
      ruta: '/textos',
      etiqueta: 'Administrar textos',
    },
    {
      titulo: 'Gestión de Ejemplares',
      descripcion: 'Controla los ejemplares y su disponibilidad.',
      icono: 'bi-journals',
      ruta: '/ejemplares',
      etiqueta: 'Ver ejemplares',
    },
    {
      titulo: 'Registro de Préstamos',
      descripcion: 'Gestiona los préstamos realizados a estudiantes.',
      icono: 'bi-arrow-left-right',
      ruta: '/prestamos',
      etiqueta: 'Registrar préstamo',
    },
    {
      titulo: 'Control de Devoluciones',
      descripcion: 'Supervisa los materiales que regresan a biblioteca.',
      icono: 'bi-arrow-counterclockwise',
      ruta: '/devolucion',
      etiqueta: 'Ver devoluciones',
    },
  ];

  accesos = [
    { titulo: 'Autores', icono: 'bi-person-lines-fill', ruta: '/autor' },
    { titulo: 'Áreas', icono: 'bi-grid', ruta: '/area' },
    { titulo: 'Editoriales', icono: 'bi-building', ruta: '/editorial' },
    { titulo: 'Usuarios', icono: 'bi-people', ruta: '/usuarios' },
    { titulo: 'Roles', icono: 'bi-shield-lock', ruta: '/roles' },
    { titulo: 'Catálogo', icono: 'bi-search', ruta: '/catalogo' },
  ];
}
