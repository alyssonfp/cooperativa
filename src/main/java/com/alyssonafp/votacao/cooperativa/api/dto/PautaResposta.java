package com.alyssonafp.votacao.cooperativa.api.dto;

import java.time.Instant;

public record PautaResposta(
        Long id,
        String titulo,
        String descricao,
        Instant criadaEm
) {
}

