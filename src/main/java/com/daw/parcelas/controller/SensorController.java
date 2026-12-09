package com.daw.parcelas.controller;



import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.services.LecturaService;
import com.daw.parcelas.services.ParcelaService;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.services.SensorService;
import jakarta.validation.Valid;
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

    // Conserva en el modelo los resultados y filtros del listado.
    @GetMapping
    public String getAllSensors(@RequestParam (required = false) String q,
                                @RequestParam (required = false) String tipo, Model model) {
        if (q == null) q = "";
        if (tipo == null) tipo = "TODOS";

        var sensors = sensorService.getAllSensorsByNameAndTipo(q, tipo);
        model.addAttribute("sensors", sensors);
        var tipos = TipoSensor.values();
        model.addAttribute("tipos", tipos);
        model.addAttribute("q", q);
        model.addAttribute("tipo", tipo);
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

    // Carga el sensor solicitado para mostrar su ficha.
    @GetMapping("/{id}")
    public String getSensorById(@PathVariable Long id, Model model) {
        var sensor = sensorService.getSensorById(id);
        model.addAttribute("sensor", sensor);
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
        model.addAttribute("parcelaId", parcelaId); // Se pasa el ID de la parcela al modelo para que el formulario pueda usarlo.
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

    // Muestra todas las lecturas asociadas a un sensor específico, ordenadas por fecha y hora descendente.
    @GetMapping("/{id}/lecturas")
    public String lecturas(@PathVariable Long id, Model model) {
        model.addAttribute("sensor", sensorService.getSensorById(id));
        model.addAttribute("lecturas", lecturaService.buscarPorSensor(id));
        return "sensores/lecturas";
    }

    // Guarda un nuevo sensor o actualiza uno existente, validando los datos ingresados y asegurando que la parcela asociada no sea nula.
    @PostMapping("/save")
    public String saveSensor(@Valid @ModelAttribute("sensor") Sensor sensor,
                             BindingResult resultado,
                             @RequestParam(defaultValue = "false") boolean parcelaFija,
                             Model model) {

        // Validación adicional para asegurar que la parcela asociada no sea nula.
        if (sensor.getParcela() == null || sensor.getParcela().getId() == null) {
            if (!resultado.hasFieldErrors("parcela")) {
                resultado.rejectValue("parcela", "sensor.parcela.obligatoria");
            }
        }

        // Si hay errores de validación, se vuelve a mostrar el formulario con los datos ingresados y los mensajes de error.
        if (resultado.hasErrors()) {
            model.addAttribute("tipos", TipoSensor.values());
            model.addAttribute("parcelas", parcelaService.listarTodas());
            model.addAttribute("parcelaFija", parcelaFija
                    && sensor.getParcela() != null
                    && sensor.getParcela().getId() != null); // Mantener la parcela fija si estaba fijada antes de la validación.
            return "sensores/formulario";
        }

        sensor.setParcela(parcelaService.buscarPorId(sensor.getParcela().getId()));
        sensorService.saveSensor(sensor);
        return "redirect:/sensors";
    }

    // Elimina el sensor solicitado y vuelve al listado.
    @PostMapping("/delete/{id}")
    public String deleteSensorById(@PathVariable Long id) {
        sensorService.deleteSensorById(id);
        return "redirect:/sensors";
    }


}
