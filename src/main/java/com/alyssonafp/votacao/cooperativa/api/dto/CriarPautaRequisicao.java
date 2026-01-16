package com.alyssonafp.votacao.cooperativa.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CriarPautaRequisicao(
        @NotBlank String titulo,
        String descricao
) {
}

