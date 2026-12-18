package com.daw.parcelas.services;

import com.daw.parcelas.dto.RegistroForm;
import com.daw.parcelas.model.Usuario;

public interface UsuarioService {

    public boolean existe(String username);
    public Usuario registrar(RegistroForm form);
}
