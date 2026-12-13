package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.repository.SensorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.daw.parcelas.repository.LecturaRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SensorServiceImpl implements SensorService {

    private static final Logger logger = LoggerFactory.getLogger(SensorServiceImpl.class);

    private final SensorRepository sensorRepository;
    private final LecturaRepository lecturaRepository;

    public SensorServiceImpl(SensorRepository sensorRepository, LecturaRepository lecturaRepository1) {
        this.sensorRepository = sensorRepository;
        this.lecturaRepository = lecturaRepository1;
    }

    // Devuelve todos los sensores sin aplicar filtros.
    @Override
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAll();
    }

    // Devuelve todos los sensores cuyo nombre contiene la cadena proporcionada y cuyo tipo coincide con el proporcionado,
    // ignorando mayúsculas y minúsculas. Si el tipo es "TODOS", se devuelven todos los tipos.
    @Override
    public List<Sensor> getAllSensorsByNameAndTipo(String name, String tipo, Long parcelaId) {
        if (parcelaId != null) {
            if (tipo.equals("TODOS")) {
                return sensorRepository
                        .findAllByNameContainingIgnoreCaseAndParcelaId(name, parcelaId);
            }
            return sensorRepository
                    .findAllByNameContainingIgnoreCaseAndTipoEqualsAndParcelaId(
                            name, TipoSensor.valueOf(tipo), parcelaId);
        }

        if (tipo.equals("TODOS")) {
            return sensorRepository.findAllByNameContainingIgnoreCase(name);
        } else {
            return sensorRepository.findAllByNameContainingIgnoreCaseAndTipoEquals(name, TipoSensor.valueOf(tipo));
        }
    }

    // Devuelve el sensor solicitado o indica que no existe.
    @Override
    public Sensor getSensorById(Long id) {
        return sensorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Sensor con id " + id + " no encontrado"));
    }
    // Registra la consulta y obtiene los sensores de temperatura.
    @Override
    public List<Sensor> getAllSensorsTemperatura() {
        logger.debug("Obteniendo todos los sensores de temperatura");
        return sensorRepository.findAllByTipoEquals(TipoSensor.TEMPERATURA);
    }

    // Persiste los datos del sensor recibido y convierte el código a mayúsculas antes de guardarlo.
    @Override
    @Transactional
    public void saveSensor(Sensor sensor) {
        sensor.setCodigo(sensor.getCodigo().toUpperCase());
        sensorRepository.save(sensor);
    }

    // Elimina el sensor indicado por su identificador.
    @Override
    @Transactional
    public void deleteSensorById(Long id) {
        Sensor sensor = getSensorById(id);
        // Se borran primero las lecturas dependientes dentro de la misma transacción.
        lecturaRepository.borrarPorSensor(id);
        sensorRepository.delete(sensor);
    }

    @Override
    public List<Sensor> getAllSensorsForLecturas() {
        return sensorRepository.findAllParaLecturas();
    }

    // Al editar se excluye el propio sensor de la búsqueda de códigos duplicados.
    @Override
    public boolean codigoEnUso(String codigo, Long id) {
        return sensorRepository.findByCodigoIgnoreCase(codigo)
                .map(sensorExistente -> !sensorExistente.getId().equals(id))
                .orElse(false);
    }

}
