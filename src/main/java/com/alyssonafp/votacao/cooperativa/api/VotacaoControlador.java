package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.api.dto.*;
import com.alyssonafp.votacao.cooperativa.dominio.Voto;
import com.alyssonafp.votacao.cooperativa.negocio.PautaServico;
import com.alyssonafp.votacao.cooperativa.negocio.SessaoVotacaoServico;
import com.alyssonafp.votacao.cooperativa.negocio.VotacaoServico;
import com.alyssonafp.votacao.cooperativa.negocio.excecao.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/pautas/{pautaId}")
public class VotacaoControlador {

    private final PautaServico pautaServico;
    private final SessaoVotacaoServico sessaoServico;
    private final VotacaoServico votacaoServico;

    public VotacaoControlador(PautaServico pautaServico, SessaoVotacaoServico sessaoServico, VotacaoServico votacaoServico) {
        this.pautaServico = pautaServico;
        this.sessaoServico = sessaoServico;
        this.votacaoServico = votacaoServico;
    }

    @PostMapping("/sessao")
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResposta abrirSessao(@PathVariable Long pautaId, @RequestBody(required = false) @Valid AbrirSessaoRequisicao requisicao) {
        var pauta = pautaServico.buscarPorId(pautaId);
        int minutos = requisicao == null || requisicao.duracaoEmMinutos() == null ? 1 : requisicao.duracaoEmMinutos();
        var sessao = sessaoServico.abrir(pauta, Duration.ofMinutes(minutos));
        return new SessaoResposta(sessao.getId(), sessao.getPauta().getId(), sessao.getAbertaEm(), sessao.getEncerraEm());
    }

    @PostMapping("/votos")
    @ResponseStatus(HttpStatus.OK)
    public void votar(@PathVariable Long pautaId, @RequestBody @Valid RegistrarVotoRequisicao requisicao) {
        var pauta = pautaServico.buscarPorId(pautaId);
        var sessao = sessaoServico.buscarPorPautaId(pautaId)
                .orElseThrow(() -> new RegraNegocioException("Sessão de votação não foi aberta"));

        Voto.Opcao opcao = requisicao.opcao() == RegistrarVotoRequisicao.OpcaoVoto.SIM ? Voto.Opcao.SIM : Voto.Opcao.NAO;
        votacaoServico.votar(pauta, sessao, requisicao.cpfAssociado(), opcao);
    }

    @GetMapping("/resultado")
    public ResultadoResposta resultado(@PathVariable Long pautaId) {
        pautaServico.buscarPorId(pautaId);
        var r = votacaoServico.resultado(pautaId);
        return new ResultadoResposta(pautaId, r.total(), r.sim(), r.nao(), r.situacao());
    }
}
