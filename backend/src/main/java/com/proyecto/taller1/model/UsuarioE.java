package com.proyecto.taller1.model;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "usuarios")
public class UsuarioE implements UserDetails {

	@Id
	@Column(name = "login", nullable = false, length = 15)
	private String login;

	@Column(name = "passwd", nullable = false, length = 200)
	private String passwd;

	@Builder.Default
	@Column(name = "estado", nullable = false)
	private Integer estado = 1;

	@OneToOne
	@JoinColumn(name = "codper", unique = true, nullable = false)
	private PersonaE persona;
	
	@ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
        name="rolusu",
        joinColumns=@JoinColumn(name="login"),
        inverseJoinColumns=@JoinColumn(name="codr")
    )
	private List<Roles> roles;

	@Override
	public String getUsername() {
		return login;
	}

	@Override
	public String getPassword() {
		return passwd;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_USER"));
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return estado != null && estado == 1;
	}
}