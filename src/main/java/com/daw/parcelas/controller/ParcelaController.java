package com.daw.parcelas.controller;

import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.TipoCultivo;
import com.daw.parcelas.model.Usuario;
import com.daw.parcelas.security.UsuarioPrincipal;
import com.daw.parcelas.services.ParcelaService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.Authenticator;
import java.util.List;

@Controller
@RequestMapping("/parcelas")
public class ParcelaController {

    private final ParcelaService parcelaService;

    //Constructor
    public ParcelaController(ParcelaService parcelaService) {
        this.parcelaService = parcelaService;
    }

    //Lista de parcelas, con opción de filtrar por nombre y tipo de cultivo.
    //Muestra la superficie total de todas las parcelas
    @GetMapping
    public String listar(@RequestParam (required = false) String q,
                         @RequestParam (required = false) String tipo,
                         Model model,  @AuthenticationPrincipal UsuarioPrincipal usuario) {
        if (q == null) q = "";
        if (tipo == null) tipo = "TODOS";

        var parcelas = parcelaService.buscarPorNombreYTipo(q, tipo, usuario.getId());

        model.addAttribute("parcelas", parcelas);
        var ids = parcelas.stream().map(Parcela::getId).toList();
        model.addAttribute("parcelasConDependencias",
                ids.isEmpty() ? List.of() : parcelaService.findIdsConDependencias(ids));
        model.addAttribute("superficieTotal", parcelaService.superficieTotal(usuario.getId()));
        model.addAttribute("tipos", TipoCultivo.values());
        model.addAttribute("q", q);
        model.addAttribute("tipo", tipo);
        return "parcelas/lista";
    }

    //Muestra el detalle de una parcela por su id
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        var parcela = parcelaService.buscarPorId(id);
        model.addAttribute("parcela", parcela);
        model.addAttribute("sensores", parcelaService.sensoresDeParcela(id));
        model.addAttribute("producciones", parcelaService.produccionesDeParcela(id));
        return "parcelas/detalle";
    }

    //Muestra el formulario para crear una nueva parcela
    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("parcela", new Parcela());
        model.addAttribute("tipos", TipoCultivo.values());
        return "parcelas/formulario";
    }

    //Muestra el formulario para editar una parcela existente
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        var parcela = parcelaService.buscarPorId(id);
        model.addAttribute("parcela", parcela);
        model.addAttribute("tipos", TipoCultivo.values());
        return "parcelas/formulario";
    }

    @PostMapping()
    @Transactional
    //Guarda la parcela recibida desde el formulario y redirige a la lista de parcelas
    public String guardar(@Valid @ModelAttribute ("parcela") Parcela parcela, BindingResult resultado, Model model,
                            @AuthenticationPrincipal UsuarioPrincipal user) {
        // Si la validación falla, se vuelve al formulario para conservar los datos y mostrar los errores.
        if (resultado.hasErrors()){
            model.addAttribute("tipos", TipoCultivo.values());
            return "parcelas/formulario";
        }

        parcelaService.guardar(parcela, user.getId());
        return "redirect:/parcelas";
    }

    //Elimina la parcela con el id recibido y redirige a la lista de parcelas
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            parcelaService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Parcela eliminada correctamente");
            return "redirect:/parcelas";
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/parcelas/" + id;
        }
    }



}