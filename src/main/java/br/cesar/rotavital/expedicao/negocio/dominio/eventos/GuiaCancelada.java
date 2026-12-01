package br.cesar.rotavital.expedicao.negocio.dominio.eventos;

public record GuiaCancelada(Long guiaId, String numeroGuia, Long requisicaoId, Long hospitalId) {
}
