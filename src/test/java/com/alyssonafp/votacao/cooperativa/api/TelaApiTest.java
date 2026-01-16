package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.integracao.IntegracaoUsuarioCliente;
import com.alyssonafp.votacao.cooperativa.integracao.VerificacaoVotoResposta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TelaApiTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IntegracaoUsuarioCliente integracaoUsuarioCliente;

    @Test
    void retornaTelaFormularioParaCriarPauta() throws Exception {
        mockMvc.perform(get("/api/v1/telas/pautas/nova"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("FORMULARIO"))
                .andExpect(jsonPath("$.itens").isArray())
                .andExpect(jsonPath("$.botoes").isArray());
    }

    @Test
    void fluxoViaTela_criarPauta_abrirSessao_votar_e_resultado() throws Exception {
        when(integracaoUsuarioCliente.buscarStatusVotoPorCpf("12345678909"))
                .thenReturn(Optional.of(new VerificacaoVotoResposta("ABLE_TO_VOTE")));

        String pauta = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Pauta Tela\",\"descricao\":\"Teste\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String id = pauta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/v1/telas/pautas/" + id + "/votar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("FORMULARIO"))
                .andExpect(jsonPath("$.botoes[0].url").value("/api/v1/pautas/" + id + "/votos"));

        mockMvc.perform(post("/api/v1/pautas/" + id + "/sessao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/pautas/" + id + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"12345678909\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/telas/pautas/" + id + "/resultado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("SELECAO"))
                .andExpect(jsonPath("$.itens[0].label").isString());
    }
}

