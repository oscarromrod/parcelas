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
            throw new IllegalStateException(
                    "No se pueden generar lecturas: no hay sensores.");
        }

        List<Lectura> lecturas = new ArrayList<>();
        LocalDateTime ahora = LocalDateTime.now();

        for (int i = 0; i < 1000; i++) {
            Sensor sensor = sensores.get(i % sensores.size());
            int posicionDelSensor = i / sensores.size();

            boolean anomalia = posicionDelSensor % 50 == 49;

            double valor = switch (sensor.getTipo()) {
                case TEMPERATURA -> anomalia ? 85 : 20 + posicionDelSensor % 6;
                case HUMEDAD -> anomalia ? 150 : 50 + posicionDelSensor % 11;
                case PH -> anomalia ? 14 : 6 + posicionDelSensor % 2;
                case AGUA -> anomalia ? 200 : 30 + posicionDelSensor % 10;
                case LUZ -> anomalia ? 5000 : 500 + posicionDelSensor % 101;
            };

            LocalDateTime fecha = ahora.minusMinutes(posicionDelSensor * 30L);
            lecturas.add(new Lectura(null, fecha, valor, sensor));
        }

        lecturaRepository.saveAll(lecturas);
        return lecturas.size();
    }
}