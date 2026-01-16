package com.alyssonafp.votacao.cooperativa.api.dto;

public record ResultadoResposta(
        Long pautaId,
        long total,
        long sim,
        long nao,
        String situacao
) {
}
