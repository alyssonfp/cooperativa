package com.alyssonafp.votacao.cooperativa.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarVotoRequisicao(
        @NotBlank String cpfAssociado,
        @NotNull OpcaoVoto opcao
) {
    public enum OpcaoVoto {
        SIM,
        NAO
    }
}

