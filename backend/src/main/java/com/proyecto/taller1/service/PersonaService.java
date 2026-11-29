package com.proyecto.taller1.service;

// Importaciones DTOs
import com.proyecto.taller1.model.Dto.PersonaCreateDTO;
import com.proyecto.taller1.model.Dto.PersonaResponseDTO;

// Importaciones Entidades
import com.proyecto.taller1.model.DatosE;
import com.proyecto.taller1.model.PersonaE;
import com.proyecto.taller1.model.Telefono;
import com.proyecto.taller1.model.TelefonoId;
import com.proyecto.taller1.model.UsuarioE; // <-- Importar UsuarioE

// Importaciones Repositorios
import com.proyecto.taller1.repository.DatosRepo;
import com.proyecto.taller1.repository.PersonaRepo;
import com.proyecto.taller1.repository.TelefonoRepo;
import com.proyecto.taller1.repository.UsuarioRepo; // <-- Importar UsuarioRepo

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepo personaRepo;
    private final DatosRepo datosRepo;
    private final TelefonoRepo telefonoRepo;
    private final UsuarioRepo usuarioRepo; // <-- 1. Inyectar UsuarioRepo

    // Carpeta donde se guardan los archivos de foto (relativa al directorio de ejecución)
    @Value("${app.uploads.dir:uploads}")
    private String uploadsDir;

    @Transactional(readOnly = true)
    public List<PersonaResponseDTO> listarTodas() {
        List<PersonaE> personas = personaRepo.findAll();
        List<PersonaResponseDTO> respuesta = new ArrayList<>();

        for (PersonaE p : personas) {
            Integer ciEncontrado = datosRepo.findByPersona(p)
                    .map(DatosE::getCi)
                    .orElse(null);

            List<String> telefonosEncontrados = telefonoRepo.findByPersona(p)
                    .stream()
                    .map(tel -> tel.getId().getNumero())
                    .collect(Collectors.toList());

            // 2. Buscar si la persona tiene usuario asociado
            Optional<UsuarioE> usuarioOpt = usuarioRepo.findAll().stream()
                    .filter(u -> u.getPersona() != null && u.getPersona().getCodper().equals(p.getCodper()))
                    .findFirst();

            respuesta.add(mapearAResponseDTO(p, ciEncontrado, telefonosEncontrados, usuarioOpt.orElse(null)));
        }

        return respuesta;
    }

    @Transactional
    public PersonaResponseDTO guardarPersona(PersonaCreateDTO dto) {
        // 1. Obtener el siguiente ID sin modificar la BD
        Integer nuevoCodper = personaRepo.obtenerSiguienteCodper();

        // 2. Construir el objeto PersonaE asignando el ID manualmente
        PersonaE persona = PersonaE.builder()
                .codper(nuevoCodper)
                .nombre(dto.getNombre())
                .ap(sanitizarTexto(dto.getAp()))
                .am(sanitizarTexto(dto.getAm()))
                .genero(dto.getGenero())
                .tipoper(dto.getTipoper())
                .foto(dto.getFoto() != null && !dto.getFoto().trim().isEmpty() ? dto.getFoto() : "default.png")
                .estado(1)
                .build();

        // 3. Guardar la persona en la BD usando personaRepo
        PersonaE personaGuardada = personaRepo.save(persona);

        // 4. Guardar en la tabla de datos/CI si aplica
        if (dto.getCi() != null) {
            DatosE datos = new DatosE();
            datos.setCi(dto.getCi());
            datos.setPersona(personaGuardada);
            datosRepo.save(datos);
        }

        // 5. Guardar teléfonos asociados
        guardarTelefonosLimpios(personaGuardada, dto.getTelefonos());

        List<String> telefonosGuardados = (dto.getTelefonos() != null) ? dto.getTelefonos().stream()
                .filter(t -> t != null && !t.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList()) : new ArrayList<>();

        // 6. Mapear y retornar la respuesta DTO (al crear la persona aún no tiene usuario)
        return mapearAResponseDTO(personaGuardada, dto.getCi(), telefonosGuardados, null);
    }

    @Transactional
    public PersonaResponseDTO actualizarPersona(Integer codper, PersonaCreateDTO dto) {
        PersonaE persona = personaRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con ID: " + codper));

        persona.setNombre(dto.getNombre());
        persona.setAp(sanitizarTexto(dto.getAp()));
        persona.setAm(sanitizarTexto(dto.getAm()));
        persona.setGenero(dto.getGenero());
        persona.setTipoper(dto.getTipoper());
        if (dto.getFoto() != null && !dto.getFoto().trim().isEmpty()) {
            persona.setFoto(dto.getFoto());
        }

        PersonaE guardada = personaRepo.save(persona);

        // Actualizar DATOS (CI)
        if (dto.getCi() != null) {
            DatosE datos = datosRepo.findByPersona(guardada).orElseGet(() -> {
                DatosE nuevo = new DatosE();
                nuevo.setPersona(guardada);
                return nuevo;
            });
            datos.setCi(dto.getCi());
            datosRepo.save(datos);
        }

        // Actualizar TELEFONOS (Eliminar anteriores y guardar los nuevos)
        List<Telefono> telefonosAnteriores = telefonoRepo.findByPersona(guardada);
        if (!telefonosAnteriores.isEmpty()) {
            telefonoRepo.deleteAll(telefonosAnteriores);
            telefonoRepo.flush();
        }

        guardarTelefonosLimpios(guardada, dto.getTelefonos());

        List<String> telefonosGuardados = (dto.getTelefonos() != null) ? dto.getTelefonos().stream()
                .filter(t -> t != null && !t.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList()) : new ArrayList<>();

        // Preservar la información del usuario en caso de que ya tenga uno asignado
        UsuarioE usuarioExistente = usuarioRepo.findAll().stream()
                .filter(u -> u.getPersona() != null && u.getPersona().getCodper().equals(guardada.getCodper()))
                .findFirst().orElse(null);

        return mapearAResponseDTO(guardada, dto.getCi(), telefonosGuardados, usuarioExistente);
    }

    @Transactional
    public void cambiarEstado(Integer codper, Integer estado) {
        personaRepo.findById(codper).ifPresent(persona -> {
            persona.setEstado(estado);
            personaRepo.save(persona);
        });
    }

    @Transactional
    public void eliminarPersona(Integer codper) {
        personaRepo.deleteById(codper);
    }

    // Guarda un archivo de imagen en la carpeta uploads/ y devuelve su ruta relativa.
    public String guardarArchivoFoto(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new RuntimeException("No se recibió ninguna imagen.");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("El archivo debe ser una imagen.");
        }

        String nombreOriginal = archivo.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null) {
            int punto = nombreOriginal.lastIndexOf('.');
            if (punto >= 0) {
                extension = nombreOriginal.substring(punto).toLowerCase();
            }
        }

        String nombreArchivo = UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            Path carpeta = Paths.get(uploadsDir).toAbsolutePath().normalize();
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(nombreArchivo);
            try (InputStream in = archivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la imagen: " + e.getMessage());
        }

        return "uploads/" + nombreArchivo;
    }

    // --- MÉTODOS AUXILIARES ---

    private void guardarTelefonosLimpios(PersonaE persona, List<String> telefonos) {
        if (telefonos != null && !telefonos.isEmpty()) {
            List<String> telefonosValidos = telefonos.stream()
                    .filter(num -> num != null && !num.trim().isEmpty())
                    .distinct()
                    .collect(Collectors.toList());

            for (String num : telefonosValidos) {
                TelefonoId id = new TelefonoId();
                id.setCodper(persona.getCodper());
                id.setNumero(num.trim());

                Telefono tel = new Telefono();
                tel.setId(id);
                tel.setPersona(persona);

                telefonoRepo.save(tel);
            }
        }
    }

    private String sanitizarTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }

    // 3. Modificar el mapeador para recibir UsuarioE y setear tieneUsuario y login
    private PersonaResponseDTO mapearAResponseDTO(PersonaE p, Integer ci, List<String> telefonos, UsuarioE usuario) {
        PersonaResponseDTO response = new PersonaResponseDTO();
        response.setCodper(p.getCodper());
        response.setCi(ci);
        response.setNombre(p.getNombre());
        response.setAp(p.getAp());
        response.setAm(p.getAm());
        response.setGenero(p.getGenero());
        response.setEstado(p.getEstado());
        response.setTipoper(p.getTipoper());
        response.setFoto(p.getFoto());
        
        // Setea dinámicamente si tiene usuario y asigna el login correspondiente
        response.setTieneUsuario(usuario != null);
        response.setLogin(usuario != null ? usuario.getLogin() : null);
        
        response.setTelefonos(telefonos != null ? telefonos : new ArrayList<>());
        return response;
    }
}