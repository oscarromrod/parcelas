package com.daw.parcelas.repository;

import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.TipoCultivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParcelaRepository extends JpaRepository<Parcela, Long> {

    // Búsquedas parciales por nombre, con o sin filtro de tipo de cultivo.
    public List<Parcela> findAllByNombreContainingIgnoreCase(String nombre);

    public List<Parcela> findAllByNombreContainingIgnoreCaseAndTipoCultivoEquals(
            String nombre, TipoCultivo tipoCultivo);

    // Devuelve las parcelas ordenadas alfabéticamente por nombre.
    public List<Parcela> findAllByOrderByNombreAsc();

}
