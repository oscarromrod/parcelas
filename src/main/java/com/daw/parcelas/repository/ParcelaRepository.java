package com.daw.parcelas.repository;

import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.TipoCultivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParcelaRepository extends JpaRepository<Parcela, Long> {

    // Búsquedas parciales por nombre, con o sin filtro de tipo de cultivo.
    public List<Parcela> findAllByNombreContainingIgnoreCaseAndUsuarioId(String nombre, Long userId);

    public List<Parcela> findAllByNombreContainingIgnoreCaseAndTipoCultivoEqualsAndUsuarioId(
            String nombre, TipoCultivo tipoCultivo, Long userId);

    public List<Parcela> findAllByUsuarioId(Long userId);

    // Devuelve las parcelas ordenadas alfabéticamente por nombre.
    public List<Parcela> findAllByOrderByNombreAsc();

    @Query("""
    SELECT p.id FROM parcelas p
    WHERE p.id IN :ids
      AND (EXISTS (SELECT s.id FROM sensors s WHERE s.parcela = p)
        OR EXISTS (SELECT pr.id FROM producciones pr WHERE pr.parcela = p))
    """)
    List<Long> findIdsConDependencias(@Param("ids") List<Long> ids);

    public boolean existsByIdAndUsuarioUsername(Long id, String usuarioUsername);
}
