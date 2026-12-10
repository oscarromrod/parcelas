package com.daw.parcelas.repository;

import com.daw.parcelas.model.Lectura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    @EntityGraph(attributePaths = "sensor")
    @Query(
            value = """
            SELECT l FROM Lectura l
            WHERE (:sensorId IS NULL OR l.sensor.id = :sensorId)
              AND (:desde IS NULL OR l.fechaHora >= :desde)
              AND (:hasta IS NULL OR l.fechaHora < :hasta)
            """,
            countQuery = """
            SELECT COUNT(l) FROM Lectura l
            WHERE (:sensorId IS NULL OR l.sensor.id = :sensorId)
              AND (:desde IS NULL OR l.fechaHora >= :desde)
              AND (:hasta IS NULL OR l.fechaHora < :hasta)
            """
    )
    Page<Lectura> buscar(
            @Param("sensorId") Long sensorId,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable
    );

    @Modifying
    @Query("DELETE FROM Lectura l WHERE l.sensor.id = :sensorId")
    int borrarPorSensor(@Param("sensorId") Long sensorId);

    Optional<Lectura> findFirstBySensorIdOrderByFechaHoraDesc(Long sensorId);
    long countBySensorId(Long sensorId);
    List<Lectura> findBySensorIdOrderByFechaHoraDesc(Long sensorId); // Método para obtener todas las lecturas de un sensor específico, ordenadas por fecha y hora descendente

}