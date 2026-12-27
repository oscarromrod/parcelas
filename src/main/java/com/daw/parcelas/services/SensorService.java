package com.daw.parcelas.services;

import com.daw.parcelas.model.Sensor;

import java.util.List;

public interface SensorService {

    List<Sensor> getAllSensors();
    List<Sensor> getAllSensorsByNameAndTipo(String name, String tipo, Long parcelaId);
    Sensor getSensorById(Long id);
    List<Sensor> getAllSensorsTemperatura();
    void saveSensor(Sensor sensor, Long usuarioId);
    void deleteSensorById(Long id);
    List<Sensor> getAllSensorsForLecturas();
    //Método para comprobar si un código de sensor ya está en uso
    boolean codigoEnUso(String codigo, Long id);

}
