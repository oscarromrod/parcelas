package com.daw.parcelas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RegistroForm {

    @NotBlank(message = "Elige un nombre de usuario")
    @Size(min = 3, max = 40, message = "Entre 3 y 40 caracteres")
    @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "Solo letras, números, punto, guion y guion bajo")
    private String username;

    @NotBlank(message = "Indica tu nombre")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe una contraseña")
    @Size(min = 8, max = 72, message = "Entre 8 y 72 caracteres") // 72: límite de BCrypt
    private String password;

    @NotBlank(message = "Repite la contraseña")
    private String confirmacion;
}
