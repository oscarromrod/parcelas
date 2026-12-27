package com.daw.parcelas.controller;



import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.security.UsuarioPrincipal;
import com.daw.parcelas.services.LecturaService;
import com.daw.parcelas.services.ParcelaService;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.services.SensorService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/sensors")
public class SensorController {

    private final SensorService sensorService;
    private final ParcelaService parcelaService;
    private final LecturaService lecturaService;


    public SensorController(SensorService sensorService, ParcelaService parcelaService, LecturaService lecturaService) {
        this.sensorService = sensorService;
        this.parcelaService = parcelaService;
        this.lecturaService = lecturaService;
    }

    // Muestra todos los sensores, con la opción de filtrar por nombre, tipo y parcela.
    @GetMapping
    public String getAllSensors(@RequestParam (required = false) String q,
                                @RequestParam (required = false) String tipo,
                                @RequestParam (required = false) Long parcelaId,
                                Model model) {
        if (q == null) q = "";
        if (tipo == null) tipo = "TODOS";

        var sensors = sensorService.getAllSensorsByNameAndTipo(q, tipo, parcelaId);
        model.addAttribute("sensors", sensors);
        var tipos = TipoSensor.values();
        model.addAttribute("tipos", tipos);
        model.addAttribute("q", q);
        model.addAttribute("tipo", tipo);
        model.addAttribute("parcelaId", parcelaId);
        model.addAttribute("parcelas", parcelaService.listarTodas());
        return "sensores/lista";
    }

    // Muestra únicamente sensores cuyo tipo es temperatura.
    @GetMapping("/temperatura")
    public String getAllSensorsTemperatura(Model model) {
        var sensors = sensorService.getAllSensorsTemperatura();
        model.addAttribute("sensors", sensors);
        model.addAttribute("titulo", "Sensores de Temperatura");
        return "sensores/lista";
    }

    // Carga la ficha del sensor con el número de lecturas y la última lectura disponible, siendo null si no hay lecturas.
    @GetMapping("/{id}")
    public String getSensorById(@PathVariable Long id, Model model) {
        var sensor = sensorService.getSensorById(id);
        model.addAttribute("sensor", sensor);
        model.addAttribute("numeroLecturas", lecturaService.contarLecturasPorSensor(id));
        model.addAttribute("ultimaLectura", lecturaService.ultimaPorSensor(id).orElse(null));
        return "sensores/detalle";
    }

    // Muestra el formulario para crear un nuevo sensor, con la opción de asociarlo a una parcela.
    @GetMapping("/new")
    public String newSensor(@RequestParam (name = "parcela", required = false)
                                Long parcelaId, Model model) {
        var sensor = new Sensor();

        // Si se proporciona un ID de parcela, se asocia el sensor a esa parcela.
        if (parcelaId != null) {
            sensor.setParcela(parcelaService.buscarPorId(parcelaId));
        }

        model.addAttribute("tipos", TipoSensor.values());
        model.addAttribute("sensor", sensor);
        model.addAttribute("parcelas", parcelaService.listarTodas());
        model.addAttribute("parcelaFija", parcelaId != null); // Indica si la parcela está fijada para que el usuario no pueda cambiarla.
        return "sensores/formulario";
    }

    // Carga el sensor y las opciones de tipo para reutilizar el formulario en la edición.
    @GetMapping("/update/{id}")
    public String updateSensor(@PathVariable Long id, Model model) {
        var sensor = sensorService.getSensorById(id);
        model.addAttribute("tipos", TipoSensor.values());
        model.addAttribute("sensor", sensor);
        model.addAttribute("parcelas", parcelaService.listarTodas());
        model.addAttribute("parcelaFija", false); // En la edición, el usuario puede cambiar la parcela asociada.
        return "sensores/formulario";
    }

    // Redirige al listado de lecturas filtrado por el sensor indicado.
    @GetMapping("/{id}/lecturas")
    public String lecturas(@PathVariable Long id) {
        sensorService.getSensorById(id);
        return "redirect:/lecturas?sensor=" + id; // Redirige al listado de lecturas filtrado por el sensor indicado.
    }

    // Guarda el sensor, validando que el código no esté en uso y que los datos sean correctos. Si hay errores, vuelve al formulario con los mensajes de error.
    @PostMapping("/save")
    public String saveSensor(@Valid @ModelAttribute("sensor") Sensor sensor,
                             BindingResult resultado,
                             @RequestParam(defaultValue = "false") boolean parcelaFija,
                             Model model,
                             @AuthenticationPrincipal UsuarioPrincipal usuario) {
        if (sensorService.codigoEnUso(sensor.getCodigo(), sensor.getId())) {
            resultado.rejectValue("codigo", "sensor.codigo.duplicado", "Ya existe un sensor con ese código"
            );
        }

        if (resultado.hasErrors()) {
            model.addAttribute("tipos", TipoSensor.values());
            model.addAttribute("parcelas", parcelaService.listarTodas());
            model.addAttribute("parcelaFija", parcelaFija && sensor.getParcela() != null);
            return "sensores/formulario";
        }

        sensorService.saveSensor(sensor, usuario.getId());
        return "redirect:/sensors";
    }

    // Elimina el sensor solicitado y vuelve al listado.
    @PostMapping("/delete/{id}")
    public String deleteSensorById(@PathVariable Long id) {
        sensorService.deleteSensorById(id);
        return "redirect:/sensors";
    }


}
