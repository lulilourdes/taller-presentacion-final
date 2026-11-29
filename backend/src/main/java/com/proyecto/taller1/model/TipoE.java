
package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoE {

	@Id
	@Column(name = "codtipo")
	private Integer codtipo;

	@Column(name = "nombre", nullable = false, length = 40)
	private String nombre;

	@Column(name = "estado", nullable = false)
	private Integer estado;

	@Column(name = "sw", nullable = false)
	private Integer sw;
}
