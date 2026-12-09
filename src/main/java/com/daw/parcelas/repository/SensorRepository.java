package com.daw.parcelas.repository;

import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    public List<Sensor> findAllByTipoEquals(TipoSensor tipoSensor);
    public List<Sensor> findAllByNameContainingIgnoreCase(String name);
    public List<Sensor> findAllByNameContainingIgnoreCaseAndTipoEquals(String name, TipoSensor tipo);
    public List<Sensor> findByParcelaIdOrderByCodigoAsc(Long parcelaId); // Método para obtener todos los sensores asociados a una parcela específica, ordenados por código de forma ascendente
    public long countByParcelaId(Long parcelaId); // Método para contar el número de sensores asociados a una parcela específica
    public Optional<Sensor> findByCodigoIgnoreCase(String codigo); // Método para buscar un sensor por su código único
    List<Sensor> findAllByEstadoIgnoreCase(String estado); // Método para obtener todos los sensores cuyo estado coincide con el proporcionado, ignorando mayúsculas y minúsculas


}
