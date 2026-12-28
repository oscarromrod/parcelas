package com.daw.parcelas.repository;

import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    // se añade EntityGraph para cargar la parcela asociada a cada sensor de forma eficiente
    @EntityGraph(attributePaths = "parcela")
    List<Sensor> findAllByTipoEquals(TipoSensor tipoSensor);

    @EntityGraph(attributePaths = "parcela")
    List<Sensor> findAllByNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = "parcela")
    List<Sensor> findAllByNameContainingIgnoreCaseAndTipoEquals(String name, TipoSensor tipo);

    // no se añade EntityGraph para estos métodos ya que no es necesario cargar la parcela asociada de forma eficiente
    List<Sensor> findByParcelaIdOrderByCodigoAsc(Long parcelaId); // Método para obtener todos los sensores asociados a una parcela específica, ordenados por código de forma ascendente
    long countByParcelaId(Long parcelaId); // Método para contar el número de sensores asociados a una parcela específica

    @EntityGraph(attributePaths = "parcela")
    @Query("SELECT s FROM sensors s ORDER BY s.codigo")
    List<Sensor> findAllParaLecturas();

    @EntityGraph(attributePaths = "parcela")
    List<Sensor> findAllByNameContainingIgnoreCaseAndParcelaId(String name, Long parcelaId);

    @EntityGraph(attributePaths = "parcela")
    List<Sensor> findAllByNameContainingIgnoreCaseAndTipoEqualsAndParcelaId(
            String name, TipoSensor tipo, Long parcelaId);

    // Búsqueda por código sin distinguir mayúsculas y minúsculas.
    Optional<Sensor> findByCodigoIgnoreCase(String codigo);

    // Metodo para obtener un sensor por su ID y el ID del usuario propietario de la parcela asociada.
    Optional<Sensor> findByIdAndParcelaUsuarioId(Long id, Long usuarioId);

    // Búsqueda de sensores asociados a un usuario, con filtros opcionales por nombre, tipo y parcela.
    @EntityGraph(attributePaths = "parcela")
    @Query("""
    SELECT s FROM sensors s
    WHERE s.parcela.usuario.id = :usuarioId
      AND (:name IS NULL OR :name = ''
           OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')))
      AND (:tipo IS NULL OR s.tipo = :tipo)
      AND (:parcelaId IS NULL OR s.parcela.id = :parcelaId)
    ORDER BY s.codigo
    """)
    List<Sensor> buscarDelUsuario(
            @Param("usuarioId") Long usuarioId,
            @Param("name") String name,
            @Param("tipo") TipoSensor tipo,
            @Param("parcelaId") Long parcelaId);

}
