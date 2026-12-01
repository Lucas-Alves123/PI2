package br.cesar.rotavital.identidade;

import br.cesar.rotavital.hospitais.apresentacao.HospitaisWebController;
import br.cesar.rotavital.hospitais.negocio.aplicacao.HospitalService;
import br.cesar.rotavital.identidade.apresentacao.LoginController;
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
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {HospitaisWebController.class, LoginController.class})
@Import(SecurityConfig.class)
class SairDaSessaoTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private HospitalService hospitalService;

    @MockBean
    private AutenticacaoService autenticacao;

    @Test
    @WithMockUser
    void telasLogadasMostramBotaoDeSair() throws Exception {
        mvc.perform(get("/hospitais"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("Sair")));
    }

    @Test
    @WithMockUser
    void sairEncerraASessaoEVoltaParaOLogin() throws Exception {
        mvc.perform(post("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }

    @Test
    void semSessaoAsTelasRedirecionamParaOLogin() throws Exception {
        mvc.perform(get("/hospitais"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }
}
