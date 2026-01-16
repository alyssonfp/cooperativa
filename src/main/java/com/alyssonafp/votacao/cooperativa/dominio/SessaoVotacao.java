package com.alyssonafp.votacao.cooperativa.dominio;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "sessoes_votacao", uniqueConstraints = {
        @UniqueConstraint(name = "uk_sessao_pauta", columnNames = {"pauta_id"})
})
public class SessaoVotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @Column(nullable = false)
    private Instant abertaEm;

    @Column(nullable = false)
    private Instant encerraEm;

    public SessaoVotacao(Pauta pauta, Duration duracao) {
        this.pauta = pauta;
        this.abertaEm = Instant.now();
        this.encerraEm = abertaEm.plus(duracao);
    }

    public boolean estaAberta(Instant agora) {
        return !agora.isBefore(abertaEm) && agora.isBefore(encerraEm);
    }
}
