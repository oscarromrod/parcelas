package com.daw.parcelas.controller;

import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.services.LecturaService;
import com.daw.parcelas.services.SensorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class LecturaController {

    private final LecturaService lecturaService;
    private final SensorService sensorService;

    public LecturaController(LecturaService lecturaService, SensorService sensorService){
        this.lecturaService = lecturaService;
        this.sensorService = sensorService;
    }

    // Los parámetros de fecha son opcionales; Pageable aplica por defecto 20 filas y fecha descendente.
    @GetMapping("/lecturas")
    public String listar(
            @RequestParam(required = false) Long sensor,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(
                    size = 20,
                    sort = "fechaHora",
                    direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        boolean rangoInvalido = desde != null && hasta != null && desde.isAfter(hasta);

        Page<?> lecturas = lecturaService.buscar(sensor, desde, hasta, pageable);

        // Se conservan en el modelo los filtros para volver a mostrarlos y mantenerlos al paginar.
        model.addAttribute("lecturas", lecturas);
        model.addAttribute("sensores", sensorService.getAllSensorsForLecturas());
        model.addAttribute("sensorSel", sensor);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("rangoInvalido", rangoInvalido);

        return "lecturas/lista";
    }
}
