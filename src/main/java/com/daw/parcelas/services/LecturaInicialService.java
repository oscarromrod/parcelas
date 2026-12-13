package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.model.Sensor;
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
        // Evita duplicar los datos de ejemplo cuando la aplicación vuelve a arrancar.
        if (lecturaRepository.count() > 0) {
            return 0;
        }

        List<Sensor> sensores = sensorRepository.findAll();
        if (sensores.isEmpty()) {
            return 0;
        }

        List<Lectura> lecturas = new ArrayList<>();
        LocalDateTime ahora = LocalDateTime.now();

        // Se reparten 1.000 lecturas en rotación; cada sensor avanza en intervalos de 30 minutos.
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