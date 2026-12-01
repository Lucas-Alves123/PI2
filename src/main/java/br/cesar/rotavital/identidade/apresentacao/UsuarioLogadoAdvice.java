package br.cesar.rotavital.identidade.apresentacao;

import br.cesar.rotavital.identidade.negocio.aplicacao.AutenticacaoService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/** Disponibiliza o nome de quem está logado para a barra lateral de todas as telas. */
@ControllerAdvice
public class UsuarioLogadoAdvice {

    private final AutenticacaoService autenticacao;

    public UsuarioLogadoAdvice(AutenticacaoService autenticacao) {
        this.autenticacao = autenticacao;
    }

    @ModelAttribute("usuarioLogado")
    public String usuarioLogado(Principal principal) {
        return principal == null ? null : autenticacao.nomeDeExibicao(principal.getName());
    }
}
