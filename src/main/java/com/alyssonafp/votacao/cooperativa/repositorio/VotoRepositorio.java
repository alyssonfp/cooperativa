package com.alyssonafp.votacao.cooperativa.repositorio;

import com.alyssonafp.votacao.cooperativa.dominio.Voto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VotoRepositorio extends JpaRepository<Voto, Long> {

    Optional<Voto> findByPautaIdAndCpfAssociado(Long pautaId, String cpfAssociado);

    @Query("select coalesce(sum(case when v.opcao = 'SIM' then 1 else 0 end), 0) from Voto v where v.pauta.id = :pautaId")
    long contarSim(@Param("pautaId") Long pautaId);

    @Query("select coalesce(sum(case when v.opcao = 'NAO' then 1 else 0 end), 0) from Voto v where v.pauta.id = :pautaId")
    long contarNao(@Param("pautaId") Long pautaId);

    long countByPautaId(Long pautaId);
}
