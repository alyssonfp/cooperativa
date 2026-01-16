package com.alyssonafp.votacao.cooperativa.repositorio;

import com.alyssonafp.votacao.cooperativa.dominio.SessaoVotacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessaoVotacaoRepositorio extends JpaRepository<SessaoVotacao, Long> {
    Optional<SessaoVotacao> findByPautaId(Long pautaId);
}

