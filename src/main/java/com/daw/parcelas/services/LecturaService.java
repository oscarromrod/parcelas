package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface LecturaService {

    long contarLecturas();
    long contarLecturasPorSensor(Long sensorId);
    Optional<Lectura> ultimaPorSensor(Long sensorId);

    Page<Lectura> buscar(
            Long sensorId,
            LocalDate desde,
            LocalDate hasta,
            Pageable pageable
    );
    List<Lectura> buscarPorSensor(Long sensorId);
}
