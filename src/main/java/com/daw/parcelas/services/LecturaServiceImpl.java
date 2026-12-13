package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.repository.LecturaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LecturaServiceImpl implements LecturaService {

    private final LecturaRepository lecturaRepository;

    public LecturaServiceImpl(LecturaRepository lecturaRepository) {
        this.lecturaRepository = lecturaRepository;
    }

    // Implementación del método para contar todas las lecturas
    @Override
    public long contarLecturas() {
        return lecturaRepository.count();
    }

    // Implementación del método para obtener todas las lecturas de un sensor específico, ordenadas por fecha y hora descendente
    @Override
    public List<Lectura> buscarPorSensor(Long sensorId) {
        return lecturaRepository.findBySensorIdOrderByFechaHoraDesc(sensorId);
    }

    // Implementación del método para buscar lecturas con filtros de fecha y paginación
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

        // El límite final exclusivo incluye todas las horas del día seleccionado como "hasta".
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime finExclusivo =
                hasta == null ? null : hasta.plusDays(1).atStartOfDay();

        return lecturaRepository.buscar(sensorId, inicio, finExclusivo, pageable);
    }

    // Implementación del método para contar las lecturas de un sensor específico
    @Override
    public long contarLecturasPorSensor(Long sensorId) {
        return lecturaRepository.countBySensorId(sensorId);
    }

    // Implementación del método para obtener la última lectura de un sensor específico
    @Override
    public Optional<Lectura> ultimaPorSensor(Long sensorId) {
        return lecturaRepository.findFirstBySensorIdOrderByFechaHoraDesc(sensorId);
    }
}
