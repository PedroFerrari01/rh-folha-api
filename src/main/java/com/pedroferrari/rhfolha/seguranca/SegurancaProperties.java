package com.pedroferrari.rhfolha.seguranca;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração de acesso. Nada tem valor padrão: segredo do JWT e senhas vêm do ambiente
 * (variáveis RHFOLHA_SEGURANCA_...), então a aplicação não sobe com credencial esquecida no código.
 *
 * @param jwtSegredo       chave HMAC do token, com pelo menos 32 caracteres
 * @param tokenMinutos     validade do token
 * @param usuarioRh        usuário com permissão de leitura e escrita
 * @param senhaRh          senha desse usuário
 * @param usuarioConsulta  usuário somente leitura
 * @param senhaConsulta    senha desse usuário
 */
@ConfigurationProperties("rhfolha.seguranca")
public record SegurancaProperties(String jwtSegredo, long tokenMinutos, String usuarioRh, String senhaRh,
                                  String usuarioConsulta, String senhaConsulta) {

    public SegurancaProperties {
        if (jwtSegredo == null || jwtSegredo.length() < 32) {
            throw new IllegalStateException("rhfolha.seguranca.jwt-segredo precisa ter pelo menos 32 caracteres");
        }
        if (isVazio(usuarioRh) || isVazio(senhaRh) || isVazio(usuarioConsulta) || isVazio(senhaConsulta)) {
            throw new IllegalStateException("Defina usuário e senha de RH e de consulta (rhfolha.seguranca.*)");
        }
        if (tokenMinutos <= 0) {
            tokenMinutos = 60;
        }
    }

    private static boolean isVazio(String s) {
        return s == null || s.isBlank();
    }
}
