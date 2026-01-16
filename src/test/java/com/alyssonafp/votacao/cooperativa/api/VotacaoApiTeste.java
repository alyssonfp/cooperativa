package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.integracao.IntegracaoUsuarioCliente;
import com.alyssonafp.votacao.cooperativa.integracao.VerificacaoVotoResposta;
import com.alyssonafp.votacao.cooperativa.repositorio.PautaRepositorio;
import com.alyssonafp.votacao.cooperativa.repositorio.SessaoVotacaoRepositorio;
import com.alyssonafp.votacao.cooperativa.repositorio.VotoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VotacaoApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    VotoRepositorio votoRepositorio;

    @Autowired
    SessaoVotacaoRepositorio sessaoVotacaoRepositorio;

    @Autowired
    PautaRepositorio pautaRepositorio;

    @MockitoBean
    IntegracaoUsuarioCliente integracaoUsuarioCliente;

    @BeforeEach
    void limparBase() {
        votoRepositorio.deleteAll();
        sessaoVotacaoRepositorio.deleteAll();
        pautaRepositorio.deleteAll();
    }

    @Test
    void fluxoBasico_criarPauta_abrirSessao_votar_resultado() throws Exception {
        when(integracaoUsuarioCliente.buscarStatusVotoPorCpf("12345678909"))
                .thenReturn(Optional.of(new VerificacaoVotoResposta("ABLE_TO_VOTE")));

        String pauta = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Pauta X\",\"descricao\":\"Teste\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        String id = pauta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(post("/api/v1/pautas/" + id + "/sessao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pautaId").value(Long.parseLong(id)));

        mockMvc.perform(post("/api/v1/pautas/" + id + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"12345678909\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pautas/" + id + "/resultado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.sim").value(1))
                .andExpect(jsonPath("$.nao").value(0));
    }

    @Test
    void naoPermiteVotoDuplicado() throws Exception {
        when(integracaoUsuarioCliente.buscarStatusVotoPorCpf("12345678909"))
                .thenReturn(Optional.of(new VerificacaoVotoResposta("ABLE_TO_VOTE")));

        String pauta = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Pauta Y\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String id = pauta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(post("/api/v1/pautas/" + id + "/sessao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/pautas/" + id + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"12345678909\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/pautas/" + id + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"12345678909\",\"opcao\":\"NAO\"}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
