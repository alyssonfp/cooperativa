package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.api.dto.CriarPautaRequisicao;
import com.alyssonafp.votacao.cooperativa.api.dto.PautaResposta;
import com.alyssonafp.votacao.cooperativa.negocio.PautaServico;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pautas")
public class PautaControlador {

    private final PautaServico pautaServico;

    public PautaControlador(PautaServico pautaServico) {
        this.pautaServico = pautaServico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PautaResposta criar(@RequestBody @Valid CriarPautaRequisicao requisicao) {
        var pauta = pautaServico.criar(requisicao.titulo(), requisicao.descricao());
        return new PautaResposta(pauta.getId(), pauta.getTitulo(), pauta.getDescricao(), pauta.getCriadaEm());
    }

    @GetMapping
    public List<PautaResposta> listar() {
        return pautaServico.listar().stream()
                .map(p -> new PautaResposta(p.getId(), p.getTitulo(), p.getDescricao(), p.getCriadaEm()))
                .toList();
    }

    @GetMapping("/{id}")
    public PautaResposta buscar(@PathVariable Long id) {
        var pauta = pautaServico.buscarPorId(id);
        return new PautaResposta(pauta.getId(), pauta.getTitulo(), pauta.getDescricao(), pauta.getCriadaEm());
    }
}

