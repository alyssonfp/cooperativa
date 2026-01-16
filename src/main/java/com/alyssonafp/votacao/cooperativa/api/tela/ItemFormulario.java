package com.alyssonafp.votacao.cooperativa.api.tela;

public record ItemFormulario(
        String id,
        TipoItemFormulario tipo,
        String label,
        Object valor
) {
}

