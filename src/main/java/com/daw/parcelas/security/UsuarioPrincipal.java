package com.daw.parcelas.security;

import com.daw.parcelas.model.Usuario;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UsuarioPrincipal implements UserDetails, CredentialsContainer {

    private final Long id;
    private final String username;
    private String password;   // no final: se borra tras autenticar
    private final String nombre;
    private final String rol;

    public UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.username = usuario.getUsername();
        this.password = usuario.getPassword();
        this.nombre = usuario.getNombre();
        this.rol = usuario.getRol().name();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    /**
     * Spring Security llama a este método justo después de un login correcto:
     * así el hash de la contraseña no se queda guardado en la sesión.
     */
    @Override
    public void eraseCredentials() {
        this.password = null;
    }

    // isAccountNonExpired(), isAccountNonLocked(), isCredentialsNonExpired() e isEnabled()
    // tienen implementación por defecto (true) en la interfaz UserDetails.
}