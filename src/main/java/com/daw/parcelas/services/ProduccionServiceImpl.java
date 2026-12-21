package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.repository.ProduccionRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProduccionServiceImpl implements ProduccionService {

    private final ProduccionRepository produccionRepository;

    public ProduccionServiceImpl(ProduccionRepository produccionRepository) {
        this.produccionRepository = produccionRepository;
    }

    // Combina los filtros disponibles y conserva el orden por fecha descendente.
    @Override
    public List<Produccion> buscarPorProductoYCalidad(
            Producto producto, Calidad calidad, Long parcelaId) {

        if (producto != null && calidad != null && parcelaId != null) {
            return produccionRepository
                    .findAllByProductoAndCalidadAndParcelaIdOrderByFechaRecoleccionDesc(producto, calidad, parcelaId);
        }

        if (producto != null && parcelaId != null) {
            return produccionRepository
                    .findAllByProductoAndParcelaIdOrderByFechaRecoleccionDesc(producto, parcelaId);
        }
        if (calidad != null && parcelaId != null) {
            return produccionRepository
                    .findAllByCalidadAndParcelaIdOrderByFechaRecoleccionDesc(calidad, parcelaId);
        }
        if (parcelaId != null) {
            return produccionRepository
                    .findAllByParcelaIdOrderByFechaRecoleccionDesc(parcelaId);
        }

        if (producto != null && calidad != null) {
            return produccionRepository
                    .findAllByProductoAndCalidadOrderByFechaRecoleccionDesc(producto, calidad);
        }
        if (producto != null) {
            return produccionRepository
                    .findAllByProductoOrderByFechaRecoleccionDesc(producto);
        }
        if (calidad != null) {
            return produccionRepository
                    .findAllByCalidadOrderByFechaRecoleccionDesc(calidad);
        }
        return produccionRepository.findAllByOrderByFechaRecoleccionDesc();
    }

    @Override
    public List<Produccion> buscarPorProductoYCalidad(
            Producto producto, Calidad calidad, Long parcelaId, Long userId) {
        return produccionRepository.buscarDelUsuario(userId, producto, calidad, parcelaId);
    }

    // Devuelve la producción o lanza la excepción
    @Override
    @PreAuthorize("@produccionServiceImpl.esPropiedad(#id, authentication)")
    public Produccion buscarPorId(Long id) {
        return produccionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producción con id " + id + " no encontrada"));
    }

    // Guarda una producción nueva o actualiza la existente si ya tiene identificador.
    @Override
    @Transactional
    public Produccion guardar(Produccion produccion) {
        return produccionRepository.save(produccion);
    }

    // Elimina la producción indicada por su identificador.
    @Override
    @Transactional
    public void eliminar(Long id) {
        produccionRepository.deleteById(id);
    }

    // Suma las cantidades registradas para mostrar el total en el panel.
    @Override
    public double kilosTotales() {
        return produccionRepository.findAll()
                .stream()
                .mapToDouble(Produccion::getCantidadKg)
                .sum();
    }

    // Cuenta las producciones de la calidad indicada para el indicador del panel.
    @Override
    public long contarPorCalidad(Calidad calidad) {
        return produccionRepository.countByCalidad(calidad);
    }

    // Obtiene las cinco producciones más recientes mediante una consulta del repositorio.
    @Override
    public List<Produccion> ultimas() {
        return produccionRepository.findTop5ByOrderByFechaRecoleccionDesc();
    }

    @Override
    public List<Produccion> getAllProducciones(Long userId) {
        return produccionRepository.findAllByParcelaUsuarioId(userId);
    }

    public boolean esPropiedad(Long id, Authentication auth) {
        return produccionRepository.existsByIdAndParcelaUsuarioUsername(id, auth.getName());
    }
}