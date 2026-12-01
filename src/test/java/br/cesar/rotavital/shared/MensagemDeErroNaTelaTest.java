package br.cesar.rotavital.shared;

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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = HospitaisWebController.class)
@Import(SecurityConfig.class)
@WithMockUser
class MensagemDeErroNaTelaTest {

    private static final String ERRO = "Já existe hospital com o CNPJ 00.000.000/0001-00";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private HospitalService hospitalService;

    @MockBean
    private AutenticacaoService autenticacao;

    @Test
    void regraVioladaVoltaParaATelaComAMensagem() throws Exception {
        when(hospitalService.cadastrar(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new RegraDeNegocioException(ERRO));

        mvc.perform(post("/hospitais/cadastrar")
                        .param("nome", "Hospital Sintético A").param("cnpj", "00.000.000/0001-00")
                        .param("logradouro", "Rua Exemplo, 1").param("cidade", "Recife").param("estado", "PE")
                        .param("telefone", "(81) 0000-0000").param("email", "contato@exemplo.local")
                        .param("responsavel", "Responsável Sintético"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospitais"))
                .andExpect(flash().attribute("erro", ERRO));
    }

    @Test
    void telaMostraAMensagemDeErroRecebida() throws Exception {
        mvc.perform(get("/hospitais").flashAttr("erro", ERRO))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("class=\"alert-error\"")))
                .andExpect(content().string(containsString(ERRO)));
    }
}
