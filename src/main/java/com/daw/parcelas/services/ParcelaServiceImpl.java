package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.*;
import com.daw.parcelas.repository.ParcelaRepository;
import com.daw.parcelas.repository.ProduccionRepository;
import com.daw.parcelas.repository.SensorRepository;
import com.daw.parcelas.repository.UsuarioRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ParcelaServiceImpl implements ParcelaService {

    private final ParcelaRepository parcelaRepository;
    private final SensorRepository sensorRepository;
    private final ProduccionRepository produccionRepository;
    private final UsuarioRepository usuarioRepository;

    //Constructor
    public ParcelaServiceImpl(ParcelaRepository parcelaRepository, SensorRepository sensorRepository, ProduccionRepository produccionRepository, UsuarioRepository usuarioRepository) {
        this.parcelaRepository = parcelaRepository;
        this.sensorRepository = sensorRepository;
        this.produccionRepository = produccionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public boolean esPropiedad(Long parcelaId, Authentication auth){
        return parcelaRepository.existsByIdAndUsuarioUsername(parcelaId, auth.getName());
    }

    //Devuelve todas las parcelas
    @Override
    public List<Parcela> listarTodas() {
        return parcelaRepository.findAll();
    }

    @Override
    public List<Parcela> listarTodas(Long userId) {
        return parcelaRepository.findAllByUsuarioId(userId);
    }

    //Buscar parcelas filtrando por nombre y tipo de cultivo
    @Override
    public List<Parcela> buscarPorNombreYTipo(String nombre, String tipoCultivo, Long userId) {
        if (tipoCultivo.equals("TODOS")) {
            return parcelaRepository.findAllByNombreContainingIgnoreCaseAndUsuarioId(nombre, userId);
        } else {
            return parcelaRepository.findAllByNombreContainingIgnoreCaseAndTipoCultivoEqualsAndUsuarioId(nombre, TipoCultivo.valueOf(tipoCultivo), userId);
        }
    }

    //Buscar parcela por id. Lanza una excepción si no se encuentra la parcela
    @Override
    @PreAuthorize("@parcelaServiceImpl.esPropiedad(#id, authentication)")
    public Parcela buscarPorId(Long id) {
        return parcelaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parcela con id  " + id + " no encontrada"));
    }

    @Override
    @Transactional
    public void guardar(Parcela parcela, Long userId) {
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario con id " + userId + " no encontrado"));

        parcela.setUsuario(usuario);
        usuario.anadirParcela(parcela);

        parcelaRepository.save(parcela);
    }

    //Eliminar parcela
    @Override
    @Transactional
    @PreAuthorize("@parcelaServiceImpl.esPropiedad(#id, authentication)")
    public void eliminar(Long id) {
        Parcela parcela = buscarPorId(id);
        long sensores = sensorRepository.countByParcelaId(id);
        long producciones = produccionRepository.countByParcelaId(id);

        // La parcela solo se puede eliminar cuando no quedan entidades asociadas.
        if (sensores > 0 || producciones > 0) {
            throw new IllegalStateException(
                    "No se puede eliminar «%s»: tiene %d sensor(es) y %d producción(es) asociados"
                            .formatted(parcela.getNombre(), sensores, producciones));
        }
        parcelaRepository.delete(parcela);
    }
    //Calcula la superficie total de todas las parcelas
    @Override
    public double superficieTotal() {
        return parcelaRepository.findAll()
                .stream()
                .mapToDouble(Parcela::getSuperficie)
                .sum();
    }

    // Cuenta el número total de parcelas
    @Override
    public long contar() {
        return parcelaRepository.count();
    }

    @Override
    public List<Long> findIdsConDependencias(List<Long> ids) {
        return parcelaRepository.findIdsConDependencias(ids);
    }

    @Override
    public List<Sensor> sensoresDeParcela(Long id) {
        return sensorRepository.findByParcelaIdOrderByCodigoAsc(id);
    }

    @Override
    public List<Produccion> produccionesDeParcela(Long id) {
        return produccionRepository.findAllByParcelaIdOrderByFechaRecoleccionDesc(id);
    }

}