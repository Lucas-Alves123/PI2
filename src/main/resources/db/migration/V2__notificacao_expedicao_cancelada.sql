-- Novo tipo de notificação: cancelamento de expedição (evento GuiaCancelada).
-- Só amplia a lista de valores aceitos; nenhuma linha existente é alterada.
ALTER TABLE notificacao DROP CONSTRAINT notificacao_tipo_check;
ALTER TABLE notificacao ADD CONSTRAINT notificacao_tipo_check
    CHECK (tipo IN ('NOVA_REQUISICAO', 'REQUISICAO_ATENDIDA', 'BOLSA_VENCENDO', 'BOLSA_VENCIDA',
                    'EXPEDICAO_INICIADA', 'EXPEDICAO_CANCELADA', 'ENTREGA_CONCLUIDA', 'ALERTA_TEMPERATURA'));
