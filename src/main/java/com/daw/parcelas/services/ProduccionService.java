package com.daw.parcelas.services;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;

import java.util.List;

public interface ProduccionService {
    // Combina los filtros disponibles y conserva el orden por fecha descendente.
    List<Produccion> buscarPorProductoYCalidad(
            Producto producto, Calidad calidad, Long parcelaId);

    List<Produccion> buscarPorProductoYCalidad(Producto producto, Calidad calidad, Long parcelaId, Long userId);
    Produccion buscarPorId(Long id);
    Produccion guardar(Produccion produccion);
    void eliminar(Long id);
    double kilosTotales();
    long contarPorCalidad(Calidad calidad);
    List<Produccion> ultimas();

    List<Produccion> getAllProducciones(Long userId);
}