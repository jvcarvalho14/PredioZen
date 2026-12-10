package com.prediozen.identidade.repository;

import com.prediozen.TestcontainersConfiguration;
import com.prediozen.identidade.domain.Perfil;
import com.prediozen.identidade.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional

public class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repository;

    @Test
    void encontrarBuscandoEmailMaiusculo(){
        repository.save(new Usuario("Joaozinho", "joaozinho@email.com", "senhahash39yhdujcijiuf0udji", Perfil.MORADOR));

        Optional<Usuario> resultado = repository.buscarPorEmail("JOAOZINHO@EMAIL.COM");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getEmail()).isEqualTo("joaozinho@email.com");
    }

    @Test
    void deveAcusarEmailCadastrado(){

        repository.save(new Usuario("Carol", "carol@email.com", "amddapmfapnf", Perfil.SINDICO));

        boolean existe = repository.emailJaCadastrado("carol@email.com");

        assertThat(existe).isTrue();
    }

    @Test
    void deveAcusarEmailNaoCadastrado(){
        boolean existe = repository.emailJaCadastrado("maria@email.com");

        assertThat(existe).isFalse();
    }



}
