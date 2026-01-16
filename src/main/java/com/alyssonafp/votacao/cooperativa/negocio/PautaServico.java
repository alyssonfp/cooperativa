package com.alyssonafp.votacao.cooperativa.negocio;

import com.alyssonafp.votacao.cooperativa.dominio.Pauta;
import com.alyssonafp.votacao.cooperativa.negocio.excecao.RecursoNaoEncontradoException;
import com.alyssonafp.votacao.cooperativa.repositorio.PautaRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PautaServico {

    private final PautaRepositorio pautaRepositorio;

    public PautaServico(PautaRepositorio pautaRepositorio) {
        this.pautaRepositorio = pautaRepositorio;
    }

    public Pauta criar(String titulo, String descricao) {
        return pautaRepositorio.save(new Pauta(titulo, descricao));
    }

    public Pauta buscarPorId(Long id) {
        return pautaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pauta não encontrada"));
    }

    public List<Pauta> listar() {
        return pautaRepositorio.findAll();
    }
}

