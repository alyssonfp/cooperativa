package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.api.tela.*;
import com.alyssonafp.votacao.cooperativa.negocio.PautaServico;
import com.alyssonafp.votacao.cooperativa.negocio.VotacaoServico;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/telas")
public class TelaControlador {

    private final PautaServico pautaServico;
    private final VotacaoServico votacaoServico;

    public TelaControlador(PautaServico pautaServico, VotacaoServico votacaoServico) {
        this.pautaServico = pautaServico;
        this.votacaoServico = votacaoServico;
    }

    @GetMapping
    public TelaSelecao menu() {
        return TelaSelecao.criar("Menu", List.of(
                new ItemSelecao("Cadastrar pauta", "/api/v1/telas/pautas/nova", Map.of()),
                new ItemSelecao("Ver pautas", "/api/v1/telas/pautas", Map.of())
        ));
    }

    @GetMapping("/pautas/nova")
    public TelaFormulario formularioCriarPauta() {
        return TelaFormulario.criar("Nova pauta",
                List.of(
                        new ItemFormulario("titulo", TipoItemFormulario.TEXTO, "Título", null),
                        new ItemFormulario("descricao", TipoItemFormulario.TEXTO, "Descrição", null)
                ),
                List.of(
                        new BotaoTela("Salvar", "/api/v1/pautas", Map.of())
                ));
    }

    @GetMapping("/pautas")
    public TelaSelecao selecaoPautas() {
        var itens = pautaServico.listar().stream()
                .map(p -> new ItemSelecao(
                        p.getTitulo(),
                        "/api/v1/telas/pautas/" + p.getId(),
                        Map.of("pautaId", p.getId())
                ))
                .toList();
        return TelaSelecao.criar("Pautas", itens);
    }

    @GetMapping("/pautas/{pautaId}")
    public TelaSelecao selecaoAcoesDaPauta(@PathVariable Long pautaId) {
        var pauta = pautaServico.buscarPorId(pautaId);
        return TelaSelecao.criar(pauta.getTitulo(), List.of(
                new ItemSelecao("Abrir sessão", "/api/v1/telas/pautas/" + pautaId + "/sessao", Map.of()),
                new ItemSelecao("Votar", "/api/v1/telas/pautas/" + pautaId + "/votar", Map.of()),
                new ItemSelecao("Resultado", "/api/v1/telas/pautas/" + pautaId + "/resultado", Map.of())
        ));
    }

    @GetMapping("/pautas/{pautaId}/sessao")
    public TelaFormulario formularioAbrirSessao(@PathVariable Long pautaId) {
        var pauta = pautaServico.buscarPorId(pautaId);
        return TelaFormulario.criar("Abrir sessão - " + pauta.getTitulo(),
                List.of(
                        new ItemFormulario("duracaoEmMinutos", TipoItemFormulario.NUMERICO, "Duração em minutos", 1)
                ),
                List.of(
                        new BotaoTela("Abrir", "/api/v1/pautas/" + pautaId + "/sessao", Map.of())
                ));
    }

    @GetMapping("/pautas/{pautaId}/votar")
    public TelaFormulario formularioVotar(@PathVariable Long pautaId) {
        var pauta = pautaServico.buscarPorId(pautaId);
        return TelaFormulario.criar("Votar - " + pauta.getTitulo(),
                List.of(
                        new ItemFormulario("cpfAssociado", TipoItemFormulario.TEXTO, "CPF", null)
                ),
                List.of(
                        new BotaoTela("Sim", "/api/v1/pautas/" + pautaId + "/votos", Map.of("opcao", "SIM")),
                        new BotaoTela("Não", "/api/v1/pautas/" + pautaId + "/votos", Map.of("opcao", "NAO"))
                ));
    }

    @GetMapping("/pautas/{pautaId}/resultado")
    public TelaSelecao resultado(@PathVariable Long pautaId) {
        var pauta = pautaServico.buscarPorId(pautaId);
        var r = votacaoServico.resultado(pautaId);
        String resumo = "Total: %d | Sim: %d | Não: %d | Situação: %s".formatted(r.total(), r.sim(), r.nao(), r.situacao());
        return TelaSelecao.criar("Resultado - " + pauta.getTitulo(), List.of(
                new ItemSelecao(resumo, "/api/v1/telas/pautas/" + pautaId, Map.of())
        ));
    }
}

