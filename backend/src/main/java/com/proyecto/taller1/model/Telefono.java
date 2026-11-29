package com.proyecto.taller1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "telefonos")
public class Telefono {

    @EmbeddedId
    private TelefonoId id = new TelefonoId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("codper")
    @JoinColumn(name = "codper")
    @JsonIgnore
    private PersonaE persona;

    public Telefono(PersonaE persona, String numero) {
        this.persona = persona;
        this.id = new TelefonoId(persona.getCodper(), numero);
    }

    public String getNumero() {
        return this.id != null ? this.id.getNumero() : null;
    }

    public void setNumero(String numero) {
        if (this.id == null) {
            this.id = new TelefonoId();
        }
        this.id.setNumero(numero);
    }
}