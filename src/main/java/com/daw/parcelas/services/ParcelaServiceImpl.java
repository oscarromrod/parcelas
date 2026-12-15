package com.daw.parcelas.services;

import com.daw.parcelas.exceptions.RecursoNoEncontradoException;
import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoCultivo;
import com.daw.parcelas.repository.ParcelaRepository;
import com.daw.parcelas.repository.ProduccionRepository;
import com.daw.parcelas.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ParcelaServiceImpl implements ParcelaService {

    private final ParcelaRepository parcelaRepository;
    private final SensorRepository sensorRepository;
    private final ProduccionRepository produccionRepository;

    //Constructor
    public ParcelaServiceImpl(ParcelaRepository parcelaRepository, SensorRepository sensorRepository, ProduccionRepository produccionRepository) {
        this.parcelaRepository = parcelaRepository;
        this.sensorRepository = sensorRepository;
        this.produccionRepository = produccionRepository;
    }

    //Devuelve todas las parcelas
    @Override
    public List<Parcela> listarTodas() {
        return parcelaRepository.findAll();
    }

    //Buscar parcelas filtrando por nombre y tipo de cultivo
    @Override
    public List<Parcela> buscarPorNombreYTipo(String nombre, String tipoCultivo) {
        if (tipoCultivo.equals("TODOS")) {
            return parcelaRepository.findAllByNombreContainingIgnoreCase(nombre);
        } else {
            return parcelaRepository.findAllByNombreContainingIgnoreCaseAndTipoCultivoEquals(nombre, TipoCultivo.valueOf(tipoCultivo));
        }
    }

    //Buscar parcela por id. Lanza una excepción si no se encuentra la parcela
    @Override
    public Parcela buscarPorId(Long id) {
        return parcelaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parcela con id  " + id + " no encontrada"));
    }

    //Guardar parcela
    @Override
    @Transactional
    public Parcela guardar(Parcela parcela) {
        return parcelaRepository.save(parcela);
    }

    //Eliminar parcela
    @Override
    @Transactional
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