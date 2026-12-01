package com.daw.parcelas.repository;

import com.daw.parcelas.model.Lectura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {
    Optional<Lectura> findFirstBySensorIdOrderByFechaHoraDesc(Long sensorId);
    long countBySensorId(Long sensorId);
}