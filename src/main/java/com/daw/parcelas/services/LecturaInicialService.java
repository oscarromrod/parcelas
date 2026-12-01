package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.repository.LecturaRepository;
import com.daw.parcelas.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LecturaInicialService {

    private final LecturaRepository lecturaRepository;
    private final SensorRepository sensorRepository;

    public LecturaInicialService(
            LecturaRepository lecturaRepository,
            SensorRepository sensorRepository) {
        this.lecturaRepository = lecturaRepository;
        this.sensorRepository = sensorRepository;
    }

    @Transactional
    public int generarSiNoExisten() {
        if (lecturaRepository.count() > 0) {
            return 0;
        }

        List<Sensor> sensores = sensorRepository.findAll();
        if (sensores.isEmpty()) {
            return 0;
        }

        List<Lectura> lecturas = new ArrayList<>(1000);
        LocalDateTime ahora = LocalDateTime.now()
                .withSecond(0)
                .withNano(0);

        for (int i = 0; i < 1000; i++) {
            Sensor sensor = sensores.get(i % sensores.size());
            int posicionSensor = i / sensores.size();

            boolean anomalia = posicionSensor % 50 == 49;
            double valor = anomalia
                    ? valorAnomalo(sensor.getTipo())
                    : valorNormal(sensor.getTipo(), posicionSensor);

            LocalDateTime fecha = ahora.minusMinutes(posicionSensor * 30L);
            lecturas.add(new Lectura(null, fecha, valor, sensor));
        }

        lecturaRepository.saveAll(lecturas);
        return lecturas.size();
    }

    private double valorNormal(TipoSensor tipo, int posicion) {
        double ciclo = Math.sin(posicion * 2 * Math.PI / 24);

        return switch (tipo) {
            case TEMPERATURA -> 20 + 5 * ciclo;
            case HUMEDAD -> 55 + 10 * ciclo;
            case PH -> 6.5 + 0.3 * ciclo;
            case AGUA -> 30 + 8 * ciclo;
            case LUZ -> 500 + 150 * ciclo;
        };
    }

    private double valorAnomalo(TipoSensor tipo) {
        return switch (tipo) {
            case TEMPERATURA -> 85;
            case HUMEDAD -> 150;
            case PH -> 14;
            case AGUA -> 200;
            case LUZ -> 5000;
        };
    }
}