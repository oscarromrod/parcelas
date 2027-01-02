package com.daw.parcelas.services;

import com.daw.parcelas.model.Sensor;

import java.util.List;

public interface SensorService {

    List<Sensor> getAllSensorsByNameAndTipo(String name, String tipo, Long parcelaId, Long usuarioId);
    Sensor getSensorById(Long id, Long usuarioId);
    void saveSensor(Sensor sensor, Long usuarioId);
    void deleteSensorById(Long id, Long usuarioId);
    List<Sensor> getAllSensorsForLecturas();
    //Método para comprobar si un código de sensor ya está en uso
    boolean codigoEnUso(String codigo, Long id);


}
