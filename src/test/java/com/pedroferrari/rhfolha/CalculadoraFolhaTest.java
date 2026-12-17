package com.pedroferrari.rhfolha;

import com.pedroferrari.rhfolha.calculo.CalculadoraFolha;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraFolhaTest {

    @ParameterizedTest(name = "INSS de {0} = {1}")
    @CsvSource({
            "1000.00, 75.00",     // só a 1ª faixa (7,5%)
            "1412.00, 105.90",    // teto da 1ª faixa
            "3200.00, 282.82",    // 3 faixas: 105,90 + 112,92 + 63,99(84)
            "10000.00, 908.86"    // acima do teto: a contribuição para de crescer
    })
    void inssProgressivoPagaCadaFaixaComASuaAliquota(String bruto, String esperado) {
        assertThat(CalculadoraFolha.calcularInss(new BigDecimal(bruto))).isEqualByComparingTo(esperado);
    }

    @Test
    void inssNaoCobraSobreSalarioZero() {
        assertThat(CalculadoraFolha.calcularInss(BigDecimal.ZERO)).isEqualByComparingTo("0.00");
    }

    @ParameterizedTest(name = "IRRF sobre base {0} = {1}")
    @CsvSource({
            "2259.20, 0.00",      // isento até o limite da 1ª faixa
            "2917.18, 56.14",     // 15% - 381,44
            "4000.00, 237.23",    // 22,5% - 662,77 (faixa 4)
            "6000.00, 754.00"     // topo: 27,5% - 896,00
    })
    void irrfUsaAliquotaDaFaixaMenosParcelaADeduzir(String base, String esperado) {
        assertThat(CalculadoraFolha.calcularIrrf(new BigDecimal(base))).isEqualByComparingTo(esperado);
    }

    @Test
    void valeTransporteEhSeisPorCentoDoBruto() {
        assertThat(CalculadoraFolha.calcularDescontoVt(new BigDecimal("3200.00"))).isEqualByComparingTo("192.00");
    }
}
