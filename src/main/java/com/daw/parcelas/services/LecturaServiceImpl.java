package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.repository.LecturaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LecturaServiceImpl implements LecturaService {

    private final LecturaRepository lecturaRepository;

    public LecturaServiceImpl(LecturaRepository lecturaRepository) {
        this.lecturaRepository = lecturaRepository;
    }

    @Override
    public long contarLecturas() {
        return lecturaRepository.count();
    }

    // Implementación del método para obtener todas las lecturas de un sensor específico, ordenadas por fecha y hora descendente
    @Override
    public List<Lectura> buscarPorSensor(Long sensorId) {
        return lecturaRepository.findBySensorIdOrderByFechaHoraDesc(sensorId);
    }
}
