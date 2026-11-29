package com.proyecto.taller1.service;

import com.proyecto.taller1.model.AutorE;
import com.proyecto.taller1.repository.AutorRepo;
import com.proyecto.taller1.repository.TextoRepo;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class TextoAutorService {
    private final JdbcTemplate jdbc;
    private final TextoRepo textoRepo;
    private final AutorRepo autorRepo;

    public TextoAutorService(JdbcTemplate jdbc, TextoRepo textoRepo, AutorRepo autorRepo) {
        this.jdbc = jdbc;
        this.textoRepo = textoRepo;
        this.autorRepo = autorRepo;
    }

    @Transactional(readOnly = true)
    public List<AutorE> listarAutores(Integer codt) {
        verificarTexto(codt);
        List<Integer> codigos = jdbc.queryForList(
            "SELECT coda FROM escriben WHERE codt = ? ORDER BY coda", Integer.class, codt);
        List<AutorE> autores = new ArrayList<>();
        for (Integer codigo : codigos) {
            autorRepo.findById(codigo).ifPresent(autores::add);
        }
        return autores;
    }

    @Transactional
    public List<AutorE> guardarAutores(Integer codt, List<Integer> codigosAutores) {
        verificarTexto(codt);
        if (codigosAutores == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie la lista de autores");
        }
        Set<Integer> unicos = new LinkedHashSet<>(codigosAutores);
        for (Integer codigo : unicos) {
            if (codigo == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Codigo de autor nulo");
            }
            AutorE autor = autorRepo.findById(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe el autor " + codigo));
            if (!Integer.valueOf(1).equals(autor.getEstado())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor dado de baja: " + codigo);
            }
        }
        jdbc.update("DELETE FROM escriben WHERE codt = ?", codt);
        for (Integer codigo : unicos) {
            jdbc.update("INSERT INTO escriben (coda, codt) VALUES (?, ?)", codigo, codt);
        }
        return listarAutores(codt);
    }

    private void verificarTexto(Integer codt) {
        if (codt == null || !textoRepo.existsById(codt)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el texto");
        }
    }
}
