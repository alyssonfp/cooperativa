package com.alyssonafp.votacao.cooperativa.api.tela;

import java.util.List;

public record TelaFormulario(
        TipoTela tipo,
        String titulo,
        List<ItemFormulario> itens,
        List<BotaoTela> botoes
) {
    public static TelaFormulario criar(String titulo, List<ItemFormulario> itens, List<BotaoTela> botoes) {
        return new TelaFormulario(TipoTela.FORMULARIO, titulo, itens, botoes);
    }
}

