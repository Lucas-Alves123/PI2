package br.cesar.rotavital.shared.apresentacao;

import br.cesar.rotavital.shared.RegraDeNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Quando uma ação de tela (POST) viola uma regra de negócio, volta para a tela da seção
 * com a mensagem da regra, em vez de exibir a página de erro genérica do servidor.
 */
@ControllerAdvice
public class ErrosDeRegraAdvice {

    @ExceptionHandler(RegraDeNegocioException.class)
    public String regraVioladaNaTela(RegraDeNegocioException erro, HttpServletRequest request)
            throws RegraDeNegocioException {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            throw erro;
        }
        RequestContextUtils.getOutputFlashMap(request).put("erro", erro.getMessage());
        return "redirect:" + secaoDe(request.getRequestURI());
    }

    /** "/hospitais/3/desativar" -> "/hospitais" */
    static String secaoDe(String uri) {
        String[] partes = uri.split("/");
        return partes.length > 1 && !partes[1].isBlank() ? "/" + partes[1] : "/";
    }
}
