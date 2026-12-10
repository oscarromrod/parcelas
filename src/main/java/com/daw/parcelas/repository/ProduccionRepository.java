package com.daw.parcelas.repository;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
    List<Produccion> findAllByOrderByFechaRecoleccionDesc();
    List<Produccion> findAllByProductoOrderByFechaRecoleccionDesc(Producto producto);
    List<Produccion> findAllByCalidadOrderByFechaRecoleccionDesc(Calidad calidad);
    List<Produccion> findAllByProductoAndCalidadOrderByFechaRecoleccionDesc(Producto producto, Calidad calidad);
    List<Produccion> findTop5ByOrderByFechaRecoleccionDesc();
    List<Produccion> findAllByParcelaIdOrderByFechaRecoleccionDesc(Long parcelaId);
    List<Produccion> findAllByProductoAndParcelaIdOrderByFechaRecoleccionDesc(Producto producto, Long parcelaId);
    List<Produccion> findAllByCalidadAndParcelaIdOrderByFechaRecoleccionDesc(Calidad calidad, Long parcelaId);
    List<Produccion> findAllByProductoAndCalidadAndParcelaIdOrderByFechaRecoleccionDesc(Producto producto, Calidad calidad, Long parcelaId);

    long countByCalidad(Calidad calidad);
    long countByParcelaId(Long parcelaId);

}
