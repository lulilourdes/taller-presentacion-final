package com.proyecto.taller1.service;

import com.proyecto.taller1.model.EjemplarE;
import com.proyecto.taller1.model.TextoE;
import com.proyecto.taller1.repository.EjemplarRepo;
import com.proyecto.taller1.repository.TextoRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class EjemplarService {

    private final EjemplarRepo ejemplarRepo;
    private final TextoRepo textoRepo;

    public EjemplarService(EjemplarRepo ejemplarRepo, TextoRepo textoRepo) {
        this.ejemplarRepo = ejemplarRepo;
        this.textoRepo = textoRepo;
    }

    // Mostrar ejemplares del texto seleccionado: 1=activos, 0=bajas, null=todos.
    @Transactional(readOnly = true)
    public List<EjemplarE> listar(Integer codt, Integer estado) {
        verificarTexto(codt);
        if (estado != null && estado != 0 && estado != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado invalido");
        }
        return ejemplarRepo.findByTextoCodt(codt).stream()
                .filter(e -> estado == null || estado.equals(e.getEstado()))
                .sorted(Comparator.comparing(EjemplarE::getCodinv))
                .toList();
    }

    @Transactional(readOnly = true)
    public EjemplarE obtener(Integer codinv) {
        return ejemplarRepo.findById(codinv).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El ejemplar no existe"));
    }

    // B-11.1: ingresar numero de inventario en el texto previamente seleccionado.
    @Transactional
    public EjemplarE guardar(Integer codt, EjemplarE datos) {
        TextoE texto = verificarTexto(codt);
        if (datos == null || datos.getCodinv() == null || datos.getCodinv() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingrese un numero de inventario valido");
        }
        if (datos.getPerResp() == null || datos.getPerResp() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique el codigo del usuario responsable (perResp)");
        }
        if (texto.getEstado() == null || texto.getEstado() != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se pueden registrar ejemplares de un texto dado de baja");
        }
        if (ejemplarRepo.existsById(datos.getCodinv())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El numero de inventario ya esta registrado");
        }
        EjemplarE ejemplar = new EjemplarE();
        ejemplar.setCodinv(datos.getCodinv());
        ejemplar.setTexto(texto);
        ejemplar.setDisponible(1); // 1=libre; 0=ocupado (se actualiza en Prestamos)
        ejemplar.setEstado(1);     // 1=activo; 0=baja
        ejemplar.setPerResp(datos.getPerResp());
        ejemplar.setPerAnula(null);
        return ejemplarRepo.saveAndFlush(ejemplar);
    }

    // B-11.2: modificar el numero de inventario, sin cambiar el texto ni su disponibilidad.
    @Transactional
    public EjemplarE actualizarInventario(Integer anterior, Integer nuevo) {
        EjemplarE ejemplar = obtener(anterior);
        if (nuevo == null || nuevo <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingrese el nuevo numero de inventario");
        }
        if (anterior.equals(nuevo)) return ejemplar;
        if (ejemplarRepo.existsById(nuevo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nuevo numero de inventario ya esta registrado");
        }
        if (ejemplar.getEstado() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede modificar un ejemplar dado de baja");
        }
        if (ejemplar.getDisponible() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede renumerar un ejemplar ocupado");
        }

        // CODINV es PK. JPA no debe modificar directamente el ID de una entidad persistida.
        // Se crea el nuevo registro y se elimina el anterior en la misma transaccion.
        // Si el anterior esta referenciado en prestamos/devoluciones, la FK impedira el cambio.
        EjemplarE reemplazo = new EjemplarE();
        reemplazo.setCodinv(nuevo);
        reemplazo.setTexto(ejemplar.getTexto());
        reemplazo.setDisponible(ejemplar.getDisponible());
        reemplazo.setEstado(ejemplar.getEstado());
        reemplazo.setPerResp(ejemplar.getPerResp());
        reemplazo.setPerAnula(ejemplar.getPerAnula());

        ejemplarRepo.saveAndFlush(reemplazo);
        ejemplarRepo.delete(ejemplar);
        ejemplarRepo.flush();
        return reemplazo;
    }

    // B-11.3: anulacion logica, conserva el registro.
    @Transactional
    public EjemplarE eliminar(Integer codinv, Integer perAnula) {
        EjemplarE ejemplar = obtener(codinv);
        if (perAnula == null || perAnula <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique el usuario que anula (perAnula)");
        }
        if (ejemplar.getEstado() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ejemplar ya esta dado de baja");
        }
        if (ejemplar.getDisponible() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede dar de baja un ejemplar ocupado");
        }
        ejemplar.setEstado(0);
        ejemplar.setPerAnula(perAnula);
        return ejemplarRepo.saveAndFlush(ejemplar);
    }

    // B-11.4: habilitar ejemplar anteriormente anulado.
    @Transactional
    public EjemplarE habilitar(Integer codinv) {
        EjemplarE ejemplar = obtener(codinv);
        if (ejemplar.getEstado() == 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ejemplar ya esta activo");
        }
        if (ejemplar.getTexto().getEstado() == null || ejemplar.getTexto().getEstado() != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede habilitar un ejemplar si su texto esta dado de baja");
        }
        ejemplar.setEstado(1);
        ejemplar.setPerAnula(null);
        return ejemplarRepo.saveAndFlush(ejemplar);
    }

    private TextoE verificarTexto(Integer codt) {
        if (codt == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Primero seleccione un texto");
        }
        return textoRepo.findById(codt).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El texto seleccionado no existe"));
    }
}
