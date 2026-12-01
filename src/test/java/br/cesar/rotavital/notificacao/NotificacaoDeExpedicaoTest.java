package br.cesar.rotavital.notificacao;

import br.cesar.rotavital.expedicao.negocio.dominio.eventos.GuiaCancelada;
import br.cesar.rotavital.notificacao.negocio.aplicacao.EventosDeDominioListener;
import br.cesar.rotavital.notificacao.negocio.aplicacao.NotificacaoService;
import br.cesar.rotavital.notificacao.negocio.dominio.TipoNotificacao;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificacaoDeExpedicaoTest {

    private final NotificacaoService notificacoes = mock(NotificacaoService.class);
    private final EventosDeDominioListener listener = new EventosDeDominioListener(notificacoes);

    @Test
    void cancelarUmaGuiaGeraNotificacaoDeExpedicaoCancelada() {
        listener.quandoGuiaCancelada(new GuiaCancelada(7L, "GUIA-123", 42L, 3L));

        verify(notificacoes).notificar(eq(TipoNotificacao.EXPEDICAO_CANCELADA),
                contains("GUIA-123"), contains("Requisição #42"));
    }
}
