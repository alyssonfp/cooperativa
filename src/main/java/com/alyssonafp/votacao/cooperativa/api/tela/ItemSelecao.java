package com.alyssonafp.votacao.cooperativa.api.tela;

import java.util.Map;

public record ItemSelecao(
        String label,
        String url,
        Map<String, Object> body
) {
}

