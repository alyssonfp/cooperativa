package com.alyssonafp.votacao.cooperativa.api.tela;

import java.util.List;

public record TelaSelecao(
        TipoTela tipo,
        String titulo,
        List<ItemSelecao> itens
) {
    public static TelaSelecao criar(String titulo, List<ItemSelecao> itens) {
        return new TelaSelecao(TipoTela.SELECAO, titulo, itens);
    }
}
