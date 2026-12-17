package com.pedroferrari.rhfolha.web.erro;

/** Conflito com o estado atual dos dados (CPF repetido, item em uso...). Vira HTTP 409. */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
