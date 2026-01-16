package com.alyssonafp.votacao.cooperativa.repositorio;

import com.alyssonafp.votacao.cooperativa.dominio.Pauta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PautaRepositorio extends JpaRepository<Pauta, Long> {
}

