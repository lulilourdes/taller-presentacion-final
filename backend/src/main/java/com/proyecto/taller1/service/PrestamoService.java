package com.proyecto.taller1.service;

import com.proyecto.taller1.model.*;
import com.proyecto.taller1.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;

@Service
public class PrestamoService {
 private final MprestamoRepo prestamos;
 private final DprestamoRepo detalles;
 private final EjemplarRepo ejemplares;
 private final DatosRepo datos;
 private final JdbcTemplate jdbc;
 public PrestamoService(MprestamoRepo prestamos,DprestamoRepo detalles,EjemplarRepo ejemplares,DatosRepo datos,JdbcTemplate jdbc){
  this.prestamos=prestamos;this.detalles=detalles;this.ejemplares=ejemplares;this.datos=datos;this.jdbc=jdbc;
 }
 public record NuevoPrestamo(LocalDate fecha,LocalDate fini,LocalDate ffin,Integer tipopres,Integer ci,List<Integer> codigosInventario) {}
 public record Estudiante(Integer ci,String nombre) {}
 public record EjemplarLibre(Integer codinv,String titulo) {}
 public record Detalle(Integer codinv,String titulo,Integer estado) {}
 public record Prestamo(Integer codp,LocalDate fecha,LocalDate fini,LocalDate ffin,Integer tipopres,Integer estado,Integer ci,String estudiante,String login,List<Detalle> detalles) {}
 private ResponseStatusException error(HttpStatus estado,String msj){return new ResponseStatusException(estado,msj);}
 private String usuario(){
  Authentication a=SecurityContextHolder.getContext().getAuthentication();
  if(a==null||!a.isAuthenticated()||a.getName()==null||a.getName().isBlank()||"anonymousUser".equals(a.getName()))throw error(HttpStatus.UNAUTHORIZED,"Debe iniciar sesion");
  return a.getName();
 }
 public Long contarPrestamosPorUsuario(String login) {

	    Long cantidad = jdbc.queryForObject(
	        "SELECT COUNT(*) FROM mprestamo WHERE login = ?",
	        Long.class,
	        login
	    );

	    return cantidad == null ? 0L : cantidad;
	}

	public Long contarMisPrestamos() {
	    return contarPrestamosPorUsuario(usuario());
	}
 private String nombre(DatosE d)
 {PersonaE p=d.getPersona();return p==null?"":String.join(" ",Arrays.asList(p.getNombre(),p.getAp(),p.getAm()).stream().filter(Objects::nonNull).toList()).trim();}
 public List<Estudiante> estudiantes()
 {return datos.findAll().stream().filter(d->d.getPersona()!=null && d.getPersona().getEstado()!=null && d.getPersona().getEstado()==1 && "P".equalsIgnoreCase(d.getPersona().getTipoper())).map(d->new Estudiante(d.getCi(),nombre(d))).sorted(Comparator.comparing(Estudiante::nombre)).toList();}
 
 public List<EjemplarLibre> libres()
 {return ejemplares.findAll().stream().filter(e->Integer.valueOf(1).equals(e.getEstado()) && Integer.valueOf(1).equals(e.getDisponible()) && e.getTexto()!=null && Integer.valueOf(1).equals(e.getTexto().getEstado())).map(e->new EjemplarLibre(e.getCodinv(),e.getTexto().getTitulo())).sorted(Comparator.comparing(EjemplarLibre::codinv)).toList();}
 
 private Prestamo vista(MprestamoE p){
  String estudiante=datos.findById(p.getCi()).map(this::nombre).orElse("CI " + p.getCi());
  List<Detalle> lista=new ArrayList<>();
  for(DprestamoE d:detalles.findByCodpOrderByCodinv(p.getCodp())){
   String titulo=ejemplares.findById(d.getCodinv()).map(e->e.getTexto().getTitulo()).orElse("Sin texto");
   lista.add(new Detalle(d.getCodinv(),titulo,d.getEstado()));
  }
  return new Prestamo(p.getCodp(),p.getFecha(),p.getFini(),p.getFfin(),p.getTipopres(),p.getEstado(),p.getCi(),estudiante,p.getLogin(),lista);
 }
 public List<Prestamo> listar(LocalDate desde,LocalDate hasta,String estudiante,Integer estado){
  String filtro=estudiante==null?"":estudiante.toLowerCase().trim();
  return prestamos.findAll().stream()
    .filter(p->desde==null||!p.getFecha().isBefore(desde))
    .filter(p->hasta==null||!p.getFecha().isAfter(hasta))
    .filter(p->estado==null||estado.equals(p.getEstado()))
    .map(this::vista)
    .filter(p->filtro.isEmpty()||p.estudiante().toLowerCase().contains(filtro)||String.valueOf(p.ci()).contains(filtro))
    .sorted(Comparator.comparing(Prestamo::codp).reversed()).toList();
 }
 public Prestamo obtener(Integer codp){return vista(prestamos.findById(codp).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Prestamo no encontrado")));}
 @Transactional
 public Prestamo guardar(NuevoPrestamo n){
  if(n==null||n.fecha()==null||n.fini()==null||n.ffin()==null)
	  throw error(HttpStatus.BAD_REQUEST,"Ingrese fecha, inicio y fin");
  if(n.fini().isAfter(n.ffin())||n.fecha().isAfter(n.ffin()))
	  throw error(HttpStatus.BAD_REQUEST,"Las fechas son inconsistentes");
  if(n.tipopres()==null||n.tipopres()<1||n.tipopres()>2)
	  throw error(HttpStatus.BAD_REQUEST,"Tipo de prestamo invalido");
  if(n.ci()==null||datos.findById(n.ci()).isEmpty())
	  throw error(HttpStatus.BAD_REQUEST,"Estudiante no registrado");
  DatosE alumno=datos.findById(n.ci()).orElseThrow();
  if(alumno.getPersona()==null||!Integer.valueOf(1).equals(alumno.getPersona().getEstado())||!"P".equalsIgnoreCase(alumno.getPersona().getTipoper()))
	  throw error(HttpStatus.BAD_REQUEST,"La persona no es un estudiante activo");
  if(n.codigosInventario()==null||n.codigosInventario().isEmpty())
	  throw error(HttpStatus.BAD_REQUEST,"Agregue al menos un ejemplar");
  Set<Integer> codigos=new LinkedHashSet<>(n.codigosInventario());
  if(codigos.size()!=n.codigosInventario().size()||codigos.contains(null))throw error(HttpStatus.BAD_REQUEST,"No repita numeros de inventario");
  
  List<EjemplarE> items=new ArrayList<>();
  for(Integer codinv:codigos.stream().sorted().toList()){
   EjemplarE e=ejemplares.bloquear(codinv).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"No existe ejemplar "+codinv));
   if(!Integer.valueOf(1).equals(e.getEstado())||!Integer.valueOf(1).equals(e.getDisponible())||!Integer.valueOf(1).equals(e.getTexto().getEstado()))throw error(HttpStatus.CONFLICT,"Ejemplar no disponible: "+codinv);
   items.add(e);
  }
  
  jdbc.execute("SELECT pg_advisory_xact_lock(7212001)");
  int codp=prestamos.findAll().stream().map(MprestamoE::getCodp).max(Integer::compareTo).orElse(0)+1;
  MprestamoE p=new MprestamoE(codp,n.fecha(),n.fini(),n.ffin(),n.tipopres(),1,n.ci(),usuario());
  prestamos.saveAndFlush(p);
  for(EjemplarE e:items){detalles.save(new DprestamoE(codp,e.getCodinv(),1));e.setDisponible(0);ejemplares.save(e);}
  detalles.flush();ejemplares.flush();
  return vista(p);
 }
 @Transactional
 public Prestamo anular(Integer codp){
  MprestamoE p=prestamos.bloquear(codp).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Prestamo no encontrado"));
  if(!Integer.valueOf(1).equals(p.getEstado()))throw error(HttpStatus.CONFLICT,"El prestamo ya esta anulado");
  List<DprestamoE> lista=detalles.findByCodpOrderByCodinv(codp);
  // Si ya hubo devolucion, la anulacion debe gestionarse con el modulo B-13.
  if(lista.stream().anyMatch(d->!Integer.valueOf(1).equals(d.getEstado())))throw error(HttpStatus.CONFLICT,"Este prestamo registra devoluciones; no se puede anular desde B-12");
  for(DprestamoE d:lista){
   EjemplarE e=ejemplares.bloquear(d.getCodinv()).orElseThrow(()->error(HttpStatus.CONFLICT,"Falta ejemplar asociado"));
   e.setDisponible(1);ejemplares.save(e);d.setEstado(0);detalles.save(d);
  }
  p.setEstado(0);prestamos.save(p);ejemplares.flush();detalles.flush();
  return vista(p);
 }
}
