package br.cesar.rotavital.identidade;

import br.cesar.rotavital.identidade.dados.UsuarioRepositoryJpa;
import br.cesar.rotavital.identidade.negocio.aplicacao.AutenticacaoService;
import br.cesar.rotavital.identidade.negocio.dominio.PerfilUsuario;
import br.cesar.rotavital.identidade.negocio.dominio.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NomeDeExibicaoTest {

    private final UsuarioRepositoryJpa repositorio = mock(UsuarioRepositoryJpa.class);
    private final AutenticacaoService autenticacao = new AutenticacaoService(repositorio);

    @Test
    void usaONomeCadastradoDoUsuario() {
        when(repositorio.findByLogin("exped1")).thenReturn(Optional.of(
                new Usuario("exped1", "hash", "Usuário Sintético - Expedição", "exped@exemplo.local", PerfilUsuario.EXPEDICAO)));

        assertThat(autenticacao.nomeDeExibicao("exped1")).isEqualTo("Usuário Sintético - Expedição");
    }

    @Test
    void semCadastroMostraOProprioLogin() {
        when(repositorio.findByLogin("desconhecido")).thenReturn(Optional.empty());

        assertThat(autenticacao.nomeDeExibicao("desconhecido")).isEqualTo("desconhecido");
    }
}
