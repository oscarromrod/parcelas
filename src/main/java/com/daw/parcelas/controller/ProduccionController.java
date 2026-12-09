package com.daw.parcelas.controller;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.services.ParcelaService;
import com.daw.parcelas.services.ProduccionService;
import jakarta.validation.Valid;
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
            Model model) {

        List<Produccion> producciones = produccionService.buscarPorProductoYCalidad(producto, calidad);

        double totalKilos = producciones.stream()
                .mapToDouble(Produccion::getCantidadKg)
                .sum();

        model.addAttribute("producciones", producciones);
        model.addAttribute("numeroPartidas", producciones.size());
        model.addAttribute("totalKilos", totalKilos);
        model.addAttribute("productoSeleccionado", producto);
        model.addAttribute("calidadSeleccionada", calidad);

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
    public String nueva(@RequestParam(name = "parcela", required = false) Long parcelaId, Model model) {
        Produccion produccion = new Produccion();
        produccion.setFechaRecoleccion(LocalDate.now());

        // Si se proporciona un ID de parcela, se asocia la producción a esa parcela.
        if (parcelaId != null) {
            produccion.setParcela(parcelaService.buscarPorId(parcelaId));
        }

        model.addAttribute("produccion", produccion);
        model.addAttribute("parcelas", parcelaService.listarTodas());
        model.addAttribute("parcelaFija", parcelaId != null); // Indica si la parcela está fijada en el formulario
        return "producciones/formulario";
    }

    // Carga la producción solicitada para mostrar su ficha de edición.
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("produccion", produccionService.buscarPorId(id));
        model.addAttribute("parcelas", parcelaService.listarTodas());
        model.addAttribute("parcelaFija", false); // Indica que la parcela no está fijada en el formulario
        return "producciones/formulario";
    }

    // Guarda la producción, ya sea una nueva o una editada, y redirige al listado de producciones.
    @PostMapping
    public String guardar(@Valid @ModelAttribute("produccion") Produccion produccion,
                          BindingResult resultado,
                          @RequestParam(defaultValue = "false") boolean parcelaFija,
                          Model model) {

        // Validación adicional: si no se ha seleccionado una parcela, se añade un error al BindingResult
        if ((produccion.getParcela() == null || produccion.getParcela().getId() == null)
                && !resultado.hasFieldErrors("parcela")) {
            resultado.rejectValue("parcela", "produccion.parcela.obligatoria");
        }

        // Si hay errores de validación, vuelve al formulario con los datos ingresados y los mensajes de error.
        if (resultado.hasErrors()) {
            model.addAttribute("parcelas", parcelaService.listarTodas());
            model.addAttribute("parcelaFija", parcelaFija
                    && produccion.getParcela() != null
                    && produccion.getParcela().getId() != null); // Mantiene la parcela fijada si estaba seleccionada previamente
            return "producciones/formulario";
        }

        produccion.setParcela(parcelaService.buscarPorId(produccion.getParcela().getId()));
        produccionService.guardar(produccion);
        return "redirect:/producciones";
    }

    // Elimina mediante POST
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        produccionService.eliminar(id);
        return "redirect:/producciones";
    }
}