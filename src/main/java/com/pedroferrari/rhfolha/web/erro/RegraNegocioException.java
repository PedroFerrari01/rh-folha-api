package com.pedroferrari.rhfolha.web.erro;

/** Pedido bem formado, mas que quebra uma regra de negócio. Vira HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
