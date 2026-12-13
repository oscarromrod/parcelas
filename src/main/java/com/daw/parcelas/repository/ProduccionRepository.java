package com.daw.parcelas.repository;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
    // se añade EntityGraph para cargar la parcela asociada a cada producción de forma eficiente
    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByOrderByFechaRecoleccionDesc();

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByProductoOrderByFechaRecoleccionDesc(Producto producto);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByCalidadOrderByFechaRecoleccionDesc(Calidad calidad);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByProductoAndCalidadOrderByFechaRecoleccionDesc(
            Producto producto, Calidad calidad);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findTop5ByOrderByFechaRecoleccionDesc();

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByParcelaIdOrderByFechaRecoleccionDesc(Long parcelaId);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByProductoAndParcelaIdOrderByFechaRecoleccionDesc(Producto producto, Long parcelaId);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByCalidadAndParcelaIdOrderByFechaRecoleccionDesc(Calidad calidad, Long parcelaId);

    @EntityGraph(attributePaths = "parcela")
    List<Produccion> findAllByProductoAndCalidadAndParcelaIdOrderByFechaRecoleccionDesc(
            Producto producto, Calidad calidad, Long parcelaId);

    // Conteos usados por los indicadores y por la protección del borrado de parcelas.
    long countByCalidad(Calidad calidad);
    long countByParcelaId(Long parcelaId);

}
