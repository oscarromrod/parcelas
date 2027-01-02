package com.daw.parcelas.controller;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.security.UsuarioPrincipal;
import com.daw.parcelas.services.ParcelaService;
import com.daw.parcelas.services.ProduccionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/producciones")
public class ProduccionController {

    private final ProduccionService produccionService;
    private final ParcelaService parcelaService;

    public ProduccionController(ProduccionService produccionService, ParcelaService parcelaService) {
        this.produccionService = produccionService;
        this.parcelaService = parcelaService;
    }

    // Publica las opciones del enum en las vistas
    @ModelAttribute("productos")
    public Producto[] productos() {
        return Producto.values();
    }

    // Publica las opciones de calidad en las vistas
    @ModelAttribute("calidades")
    public Calidad[] calidades() {
        return Calidad.values();
    }

    // Aplica los filtros seleccionados y prepara los totales de los resultados mostrados.
    @GetMapping
    public String listar(
            @RequestParam(required = false) Producto producto,
            @RequestParam(required = false) Calidad calidad,
            @RequestParam(required = false) Long parcelaId,
            Model model, @AuthenticationPrincipal UsuarioPrincipal usuario) {

        List<Produccion> producciones = produccionService.buscarPorProductoYCalidad(producto, calidad, parcelaId, usuario.getId());

        double totalKilos = producciones.stream()
                .mapToDouble(Produccion::getCantidadKg)
                .sum();

        model.addAttribute("producciones", producciones);
        model.addAttribute("numeroPartidas", producciones.size());
        model.addAttribute("totalKilos", totalKilos);
        model.addAttribute("productoSeleccionado", producto);
        model.addAttribute("calidadSeleccionada", calidad);
        model.addAttribute("parcelaSeleccionada", parcelaId);
        model.addAttribute("parcelas", parcelaService.listarTodas(usuario.getId()));
        return "producciones/lista";
    }

    // Busca la producción solicitada
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("produccion", produccionService.buscarPorId(id));
        return "producciones/detalle";
    }

    // Muestra el formulario para crear una nueva producción, con la opción de asociarla a una parcela.
    @GetMapping("/nueva")
    public String nueva(@RequestParam(name = "parcela", required = false) Long parcelaId, Model model, @AuthenticationPrincipal UsuarioPrincipal user) {
        Produccion produccion = new Produccion();
        produccion.setFechaRecoleccion(LocalDate.now());

        // Si se proporciona un ID de parcela, se asocia la producción a esa parcela.
        if (parcelaId != null) {
            produccion.setParcela(parcelaService.buscarPorId(parcelaId));
        }

        model.addAttribute("produccion", produccion);
        model.addAttribute("parcelas", parcelaService.listarTodas(user.getId()));
        model.addAttribute("parcelaFija", parcelaId != null); // Indica si la parcela está fijada en el formulario
        return "producciones/formulario";
    }

    // Carga la producción solicitada para mostrar su ficha de edición.
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, @AuthenticationPrincipal UsuarioPrincipal user) {
        model.addAttribute("produccion", produccionService.buscarPorId(id));
        model.addAttribute("parcelas", parcelaService.listarTodas(user.getId()));
        model.addAttribute("parcelaFija", false); // Indica que la parcela no está fijada en el formulario
        return "producciones/formulario";
    }

    // Guarda la producción enviada desde el formulario, ya sea nueva o editada, y redirige al listado de producciones.
    @PostMapping
    public String guardar(@Valid @ModelAttribute("produccion") Produccion produccion,
                          BindingResult resultado,
                          @RequestParam(defaultValue = "false") boolean parcelaFija,
                          Model model, @AuthenticationPrincipal UsuarioPrincipal user) {

        // Si hay errores de validación, se vuelve a mostrar el formulario con los errores.
        if (resultado.hasErrors()) {
            model.addAttribute("parcelas", parcelaService.listarTodas(user.getId()));
            model.addAttribute("parcelaFija",
                    parcelaFija && produccion.getParcela() != null);
            return "producciones/formulario";
        }

        // Si no hay errores, se guarda la producción y se redirige al listado de producciones.
        produccionService.guardar(produccion, user.getId());
        return "redirect:/producciones";
    }

    // Elimina la producción indicada por su identificador y redirige al listado de producciones.
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal user) {
        produccionService.eliminar(id, user.getId());
        return "redirect:/producciones";
    }
}