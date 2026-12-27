package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.repository.ParcelaRepository;
import com.daw.parcelas.repository.SensorRepository;
import com.daw.parcelas.repository.UsuarioRepository;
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
    private final ParcelaRepository parcelaRepository;
    private final UsuarioRepository usuarioRepository;

    public SensorServiceImpl(SensorRepository sensorRepository, LecturaRepository lecturaRepository,
                             ParcelaRepository parcelaRepository, UsuarioRepository usuarioRepository) {
        this.sensorRepository = sensorRepository;
        this.lecturaRepository = lecturaRepository;
        this.parcelaRepository = parcelaRepository;
        this.usuarioRepository = usuarioRepository;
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

    // Guarda un sensor, verificando que el usuario y la parcela asociada existen y que el código del sensor es único.
    @Override
    @Transactional
    public void saveSensor(Sensor sensor, Long usuarioId) {
        if (sensor.getId() != null) {
            sensorRepository.findByIdAndUsuarioId(sensor.getId(), usuarioId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Sensor no encontrado"));
        }

        var parcela = parcelaRepository.findByIdAndUsuarioId(sensor.getId(), usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parcela no encontrada"));

        var usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        sensor.setParcela(parcela);
        sensor.setUsuario(usuario);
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
