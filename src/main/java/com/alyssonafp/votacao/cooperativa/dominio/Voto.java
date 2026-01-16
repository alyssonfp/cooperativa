package com.alyssonafp.votacao.cooperativa.dominio;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "votos", uniqueConstraints = {
        @UniqueConstraint(name = "uk_voto_pauta_associado", columnNames = {"pauta_id", "cpf_associado"})
}, indexes = {
        @Index(name = "idx_voto_pauta", columnList = "pauta_id")
})
public class Voto {

    public enum Opcao {
        SIM,
        NAO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @Column(name = "cpf_associado", nullable = false, length = 11)
    private String cpfAssociado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Opcao opcao;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    public Voto(Pauta pauta, String cpfAssociado, Opcao opcao) {
        this.pauta = pauta;
        this.cpfAssociado = cpfAssociado;
        this.opcao = opcao;
    }
}
