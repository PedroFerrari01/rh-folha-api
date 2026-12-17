package com.pedroferrari.rhfolha.web.dto;

import java.util.List;

/** Resumo da geração em lote: o que foi gerado e o que foi pulado (e por quê). */
public record ResultadoGeracaoFolha(String mes, int geradas, int jaExistentes, int admitidosDepoisDoMes,
                                    List<HoleriteResponse> holerites) {
}
