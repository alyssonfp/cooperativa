package com.alyssonafp.votacao.cooperativa.api.dto;

import java.time.Instant;

public record SessaoResposta(
        Long id,
        Long pautaId,
        Instant abertaEm,
        Instant encerraEm
) {
}

