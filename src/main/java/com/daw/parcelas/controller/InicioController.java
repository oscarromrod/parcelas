package com.daw.parcelas.controller;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.services.LecturaService;
import com.daw.parcelas.services.ParcelaService;
import com.daw.parcelas.services.ProduccionService;
import com.daw.parcelas.services.SensorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final ParcelaService parcelaService;
    private final ProduccionService produccionService;
    private final SensorService sensorService;
    private final LecturaService lecturaService;

    public InicioController(ParcelaService parcelaService, ProduccionService produccionService, SensorService sensorService, LecturaService lecturaService) {
        this.parcelaService = parcelaService;
        this.produccionService = produccionService;
        this.sensorService = sensorService;
        this.lecturaService = lecturaService;
    }

    // Muestra la página de inicio con la información proporcionada por el servicio de parcelas
    @GetMapping("/")
    public String inicio(Model model) {
        // Recopilar información
        model.addAttribute("superficieTotal", parcelaService.superficieTotal());
        model.addAttribute("cantidadParcelas", parcelaService.contar());
        model.addAttribute("kilosTotales", produccionService.kilosTotales());
        model.addAttribute("partidasExtra", produccionService.contarPorCalidad(Calidad.EXTRA));
        model.addAttribute("ultimasRecolecciones", produccionService.ultimas());
        model.addAttribute("sensoresTotales", sensorService.getAllSensors().size());
        model.addAttribute("lecturasRegistradas", lecturaService.contarLecturas());
        return "dashboard";
    }

}
