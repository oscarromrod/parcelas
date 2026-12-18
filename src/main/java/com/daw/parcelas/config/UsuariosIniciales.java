package com.daw.parcelas.config;

import com.daw.parcelas.model.Rol;
import com.daw.parcelas.model.Usuario;
import com.daw.parcelas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class UsuariosIniciales implements CommandLineRunner {
    private String claveAdmin;
    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;

    public UsuariosIniciales(UsuarioRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Override public void run(String... args) {
        repositorio.findByUsername("admin")
                .orElseGet(() -> {
                    var admin = new Usuario("admin", codificador.encode("1234567890"), "administrador", Rol.ADMIN);
                    return repositorio.save(admin);
                });
    }
}