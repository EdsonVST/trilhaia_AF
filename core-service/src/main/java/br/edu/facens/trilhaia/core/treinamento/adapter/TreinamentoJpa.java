package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface TreinamentoJpa extends JpaRepository<TreinamentoEntity, UUID> {

    List<TreinamentoEntity> findByStatusOrderByCriadoEmAsc(StatusTreinamento status);

    List<TreinamentoEntity> findAllByOrderByCriadoEmDesc();

    @Transactional
    @Modifying
    @Query("update TreinamentoEntity t set t.status = :novo, t.historico = concat(t.historico, :linha) "
            + "where t.id = :id and t.status = :atual")
    int mudarStatus(@Param("id") UUID id, @Param("atual") StatusTreinamento atual,
                    @Param("novo") StatusTreinamento novo, @Param("linha") String linha);
}
