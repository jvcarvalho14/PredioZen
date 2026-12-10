package com.prediozen.identidade.repository;

import com.prediozen.identidade.domain.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeRepository extends JpaRepository<Unidade, Long> {

    public boolean existsByBlocoAndNumero(String bloco, String numero);


}
