package com.alyssonafp.votacao.cooperativa.api.dto;

import jakarta.validation.constraints.Positive;

public record AbrirSessaoRequisicao(
        @Positive Integer duracaoEmMinutos
) {
}

