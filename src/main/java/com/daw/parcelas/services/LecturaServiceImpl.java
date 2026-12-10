package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.repository.LecturaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    @Override
    public Page<Lectura> buscar(
            Long sensorId,
            LocalDate desde,
            LocalDate hasta,
            Pageable pageable
    ) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            return Page.empty(pageable);
        }

        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime finExclusivo =
                hasta == null ? null : hasta.plusDays(1).atStartOfDay();

        return lecturaRepository.buscar(sensorId, inicio, finExclusivo, pageable);
    }
}
