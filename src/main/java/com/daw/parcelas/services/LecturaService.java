package com.daw.parcelas.services;

import com.daw.parcelas.model.Lectura;

import java.util.List;

public interface LecturaService {

    long contarLecturas();
    List<Lectura> buscarPorSensor(Long sensorId);
}
