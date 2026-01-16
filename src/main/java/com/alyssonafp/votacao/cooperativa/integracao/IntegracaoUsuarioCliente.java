package com.alyssonafp.votacao.cooperativa.integracao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Optional;

@Component
public class IntegracaoUsuarioCliente {

    private final WebClient webClient;

    public IntegracaoUsuarioCliente(@Value("${cooperativa.integracao.usuario.url-base}") String urlBase) {
        this.webClient = WebClient.builder()
                .baseUrl(urlBase)
                .build();
    }

    public Optional<VerificacaoVotoResposta> buscarStatusVotoPorCpf(String cpf) {
        try {
            VerificacaoVotoResposta resposta = webClient.get()
                    .uri("/users/{cpf}", cpf)
                    .retrieve()
                    .bodyToMono(VerificacaoVotoResposta.class)
                    .timeout(Duration.ofSeconds(3))
                    .block();
            return Optional.ofNullable(resposta);
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw e;
        }
    }
}

