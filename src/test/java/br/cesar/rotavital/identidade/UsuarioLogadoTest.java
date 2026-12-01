package br.cesar.rotavital.identidade;

import br.cesar.rotavital.hospitais.apresentacao.HospitaisWebController;
import br.cesar.rotavital.hospitais.negocio.aplicacao.HospitalService;
import br.cesar.rotavital.identidade.apresentacao.SecurityConfig;
import br.cesar.rotavital.identidade.negocio.aplicacao.AutenticacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HospitaisWebController.class)
@Import(SecurityConfig.class)
class UsuarioLogadoTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private HospitalService hospitalService;

    @MockBean
    private AutenticacaoService autenticacao;

    @Test
    @WithMockUser(username = "atend1")
    void barraLateralMostraONomeDeQuemEstaLogado() throws Exception {
        when(autenticacao.nomeDeExibicao("atend1")).thenReturn("Usuário Sintético - Atendimento");

        mvc.perform(get("/hospitais"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Usuário Sintético - Atendimento")));
    }
}
