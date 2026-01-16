package com.alyssonafp.votacao.cooperativa.negocio;

import com.alyssonafp.votacao.cooperativa.dominio.Pauta;
import com.alyssonafp.votacao.cooperativa.dominio.SessaoVotacao;
import com.alyssonafp.votacao.cooperativa.dominio.Voto;
import com.alyssonafp.votacao.cooperativa.integracao.IntegracaoUsuarioCliente;
import com.alyssonafp.votacao.cooperativa.negocio.excecao.RegraNegocioException;
import com.alyssonafp.votacao.cooperativa.repositorio.VotoRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VotacaoServico {

    private final VotoRepositorio votoRepositorio;
    private final IntegracaoUsuarioCliente integracaoUsuarioCliente;

    public VotacaoServico(VotoRepositorio votoRepositorio, IntegracaoUsuarioCliente integracaoUsuarioCliente) {
        this.votoRepositorio = votoRepositorio;
        this.integracaoUsuarioCliente = integracaoUsuarioCliente;
    }

    public Voto votar(Pauta pauta, SessaoVotacao sessao, String cpfAssociado, Voto.Opcao opcao) {
        if (!sessao.estaAberta(Instant.now())) {
            throw new RegraNegocioException("Sessão de votação encerrada");
        }

        var status = integracaoUsuarioCliente.buscarStatusVotoPorCpf(cpfAssociado);
        if (status.isEmpty()) {
            throw new RegraNegocioException("CPF inválido");
        }
        String valor = status.get().status();
        if (!"ABLE_TO_VOTE".equalsIgnoreCase(valor)) {
            throw new RegraNegocioException("Associado não habilitado para votar");
        }

        try {
            return votoRepositorio.save(new Voto(pauta, somenteDigitos(cpfAssociado), opcao));
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Associado já votou nesta pauta");
        }
    }

    public Resultado resultado(Long pautaId) {
        long total = votoRepositorio.countByPautaId(pautaId);
        long sim = votoRepositorio.contarSim(pautaId);
        long nao = votoRepositorio.contarNao(pautaId);
        String situacao = sim > nao ? "APROVADA" : (nao > sim ? "REPROVADA" : "EMPATE");
        return new Resultado(total, sim, nao, situacao);
    }

    public record Resultado(long total, long sim, long nao, String situacao) {
    }

    private String somenteDigitos(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }
}
