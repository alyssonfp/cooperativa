package com.alyssonafp.votacao.cooperativa.negocio;

import com.alyssonafp.votacao.cooperativa.dominio.Pauta;
import com.alyssonafp.votacao.cooperativa.dominio.SessaoVotacao;
import com.alyssonafp.votacao.cooperativa.negocio.excecao.RegraNegocioException;
import com.alyssonafp.votacao.cooperativa.repositorio.SessaoVotacaoRepositorio;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class SessaoVotacaoServico {

    private final SessaoVotacaoRepositorio sessaoRepositorio;

    public SessaoVotacaoServico(SessaoVotacaoRepositorio sessaoRepositorio) {
        this.sessaoRepositorio = sessaoRepositorio;
    }

    public SessaoVotacao abrir(Pauta pauta, Duration duracao) {
        Optional<SessaoVotacao> existente = sessaoRepositorio.findByPautaId(pauta.getId());
        if (existente.isPresent()) {
            throw new RegraNegocioException("Sessão de votação já aberta para esta pauta");
        }
        return sessaoRepositorio.save(new SessaoVotacao(pauta, duracao));
    }

    public Optional<SessaoVotacao> buscarPorPautaId(Long pautaId) {
        return sessaoRepositorio.findByPautaId(pautaId);
    }
}

