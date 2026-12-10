package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

import com.daw.parcelas.model.Lectura;

import java.util.List;

public interface LecturaService {

    long contarLecturas();

    Page<Lectura> buscar(
            Long sensorId,
            LocalDate desde,
            LocalDate hasta,
            Pageable pageable
    );
    List<Lectura> buscarPorSensor(Long sensorId);
}
