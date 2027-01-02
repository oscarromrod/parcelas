package com.daw.parcelas.services;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;

import java.util.List;

public interface ProduccionService {

    List<Produccion> buscarPorProductoYCalidad(Producto producto, Calidad calidad, Long parcelaId, Long userId);
    Produccion buscarPorId(Long id);
    Produccion guardar(Produccion produccion, Long userId);
    void eliminar(Long id, Long userId);
    double kilosTotales(Long userId);
    long contarPorCalidad(Calidad calidad, Long userId);
    List<Produccion> ultimas(Long userId);
    List<Produccion> getAllProducciones(Long userId);
}