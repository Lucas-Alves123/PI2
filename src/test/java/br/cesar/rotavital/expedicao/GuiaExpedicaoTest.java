package br.cesar.rotavital.expedicao;

import br.cesar.rotavital.expedicao.negocio.dominio.GuiaExpedicao;
import br.cesar.rotavital.expedicao.negocio.dominio.StatusExpedicao;
import br.cesar.rotavital.shared.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class GuiaExpedicaoTest {

    private GuiaExpedicao guiaPadrao() {
        return new GuiaExpedicao("GUIA-1", 10L, 1L, 1L, "Motorista Sintético 01");
    }

    @Test
    void deveCancelarGuiaEmPreparacao() {
        GuiaExpedicao guia = guiaPadrao();
        guia.cancelar();
        assertThat(guia.getStatus()).isEqualTo(StatusExpedicao.CANCELADA);
    }

    @Test
    void deveCancelarGuiaEmTransito() {
        GuiaExpedicao guia = guiaPadrao();
        guia.iniciarTransito();
        guia.cancelar();
        assertThat(guia.getStatus()).isEqualTo(StatusExpedicao.CANCELADA);
    }

    @Test
    void naoDeveCancelarGuiaJaEntregue() {
        GuiaExpedicao guia = guiaPadrao();
        guia.iniciarTransito();
        guia.confirmarEntrega();
        assertThatThrownBy(guia::cancelar)
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("entregue");
        assertThat(guia.getStatus()).isEqualTo(StatusExpedicao.ENTREGUE);
    }

    @Test
    void naoDeveCancelarGuiaDuasVezes() {
        GuiaExpedicao guia = guiaPadrao();
        guia.cancelar();
        assertThatThrownBy(guia::cancelar)
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("cancelada");
    }

    @Test
    void guiaCanceladaNaoPodeSerDespachadaNemEntregue() {
        GuiaExpedicao guia = guiaPadrao();
        guia.cancelar();
        assertThatThrownBy(guia::iniciarTransito).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(guia::confirmarEntrega).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void guiaSoEstaEmAndamentoAntesDeEncerrar() {
        GuiaExpedicao guia = guiaPadrao();
        assertThat(guia.estaEmAndamento()).isTrue();
        guia.iniciarTransito();
        assertThat(guia.estaEmAndamento()).isTrue();
        guia.confirmarEntrega();
        assertThat(guia.estaEmAndamento()).isFalse();
    }
}
