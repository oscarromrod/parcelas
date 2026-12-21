package com.daw.parcelas.controller;

import com.daw.parcelas.dto.RegistroForm;
import com.daw.parcelas.services.UsuarioService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SeguridadController {

    private final UsuarioService usuarioService;

    public SeguridadController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "seguridad/login";
    }

    @RequestMapping("/acceso-denegado")
    public String accesoDenegado(HttpServletRequest request, Model model) {
        String rutaOriginal = (String) request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI);
        model.addAttribute("path", rutaOriginal != null ? rutaOriginal : request.getRequestURI());
        return "error/acceso-denegado";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("registro",new RegistroForm());
        return "seguridad/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") RegistroForm form,
                            BindingResult errores,
                            RedirectAttributes flash) {
        // Validaciones que dependen de varios campos o de la base de datos
        if (!errores.hasFieldErrors("confirmacion")
                && form.getPassword() != null && !form.getPassword().equals(form.getConfirmacion())) {
            errores.rejectValue("confirmacion", "noCoincide", "Las contraseñas no coinciden");
        }
        if (!errores.hasFieldErrors("username") && usuarioService.existe(form.getUsername().trim())) {
            errores.rejectValue("username", "duplicado", "Ese nombre de usuario ya está cogido");
        }
        if (errores.hasErrors()) {
            return "seguridad/registro";
        }

        usuarioService.registrar(form);
        flash.addFlashAttribute("mensaje", "Cuenta creada. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
