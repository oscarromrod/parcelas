package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.repository.ParcelaRepository;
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
    private final ParcelaRepository parcelaRepository;

    public ProduccionServiceImpl(ProduccionRepository produccionRepository, ParcelaRepository parcelaRepository) {
        this.parcelaRepository = parcelaRepository;
        this.produccionRepository = produccionRepository;
    }


    // Combina los filtros disponibles y conserva el orden por fecha descendente, pero solo para producciones del usuario especificado.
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

    // Guarda una produccion y verifica que la parcela asociada pertenezca al usuario autenticado.
    @Override
    @Transactional
    public Produccion guardar(Produccion produccion, Long usuarioId) {
        if (produccion.getId() != null) {
            produccionRepository.findByIdAndParcelaUsuarioId(produccion.getId(), usuarioId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producción no encontrada"));
        }

        var parcela = parcelaRepository.findByIdAndUsuarioId(
                        produccion.getParcela().getId(), usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parcela no encontrada"));

        produccion.setParcela(parcela);
        return produccionRepository.save(produccion);
    }

    // Elimina una producción y verifica que la parcela asociada pertenezca al usuario autenticado.
    @Override
    @Transactional
    public void eliminar(Long id, Long userId) {
        Produccion produccion = produccionRepository
                .findByIdAndParcelaUsuarioId(id, userId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producción no encontrada"));
        produccionRepository.delete(produccion);
    }

    // Calcula el total de kilos para un usuario específico.
    @Override
    public double kilosTotales(Long userId) {
        return produccionRepository.buscarDelUsuario(userId, null, null, null)
                .stream()
                .mapToDouble(Produccion::getCantidadKg)
                .sum();
    }

    // Cuenta el número de producciones de una calidad específica para un usuario.
    @Override
    public long contarPorCalidad(Calidad calidad, Long userId) {
        return produccionRepository.buscarDelUsuario(userId, null, calidad, null).size();
    }

    // Devuelve las últimas 5 producciones de un usuario específico.
    @Override
    public List<Produccion> ultimas(Long userId) {
        return produccionRepository.buscarDelUsuario(userId, null, null, null)
                .stream()
                .limit(5)
                .toList();
    }

    // Devuelve todas las producciones de un usuario específico.
    @Override
    public List<Produccion> getAllProducciones(Long userId) {
        return produccionRepository.findAllByParcelaUsuarioId(userId);
    }

    // Verifica si la producción pertenece al usuario autenticado.
    public boolean esPropiedad(Long id, Authentication auth) {
        return produccionRepository.existsByIdAndParcelaUsuarioUsername(id, auth.getName());
    }
}