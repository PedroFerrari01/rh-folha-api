package com.pedroferrari.rhfolha.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Descontos de INSS e IRRF por faixa progressiva (valores de referência simplificados,
 * no mesmo princípio da tabela oficial: cada faixa paga só a sua própria alíquota).
 * Todo cálculo monetário usa BigDecimal, nunca double.
 */
public final class CalculadoraFolha {

    private static final BigDecimal[] FAIXAS_INSS = {
            new BigDecimal("1412.00"), new BigDecimal("2666.68"),
            new BigDecimal("4000.03"), new BigDecimal("7786.02")
    };
    private static final BigDecimal[] ALIQUOTAS_INSS = {
            new BigDecimal("0.075"), new BigDecimal("0.09"),
            new BigDecimal("0.12"), new BigDecimal("0.14")
    };

    private static final BigDecimal[] FAIXAS_IRRF = {
            new BigDecimal("2259.20"), new BigDecimal("2826.65"),
            new BigDecimal("3751.05"), new BigDecimal("4664.68")
    };
    private static final BigDecimal[] ALIQUOTAS_IRRF = {
            BigDecimal.ZERO, new BigDecimal("0.075"),
            new BigDecimal("0.15"), new BigDecimal("0.225")
    };
    private static final BigDecimal ALIQUOTA_IRRF_TOPO = new BigDecimal("0.275");
    private static final BigDecimal[] DEDUCOES_IRRF = {
            BigDecimal.ZERO, new BigDecimal("169.44"),
            new BigDecimal("381.44"), new BigDecimal("662.77")
    };
    private static final BigDecimal DEDUCAO_IRRF_TOPO = new BigDecimal("896.00");
    private static final BigDecimal ALIQUOTA_VT = new BigDecimal("0.06");

    private CalculadoraFolha() {
    }

    /** INSS progressivo: cada faixa contribui com a sua alíquota sobre a parte do salário que cai nela. */
    public static BigDecimal calcularInss(BigDecimal salarioBruto) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal faixaAnterior = BigDecimal.ZERO;
        for (int i = 0; i < FAIXAS_INSS.length; i++) {
            if (salarioBruto.compareTo(faixaAnterior) <= 0) {
                break;
            }
            BigDecimal baseNaFaixa = salarioBruto.min(FAIXAS_INSS[i]).subtract(faixaAnterior);
            total = total.add(baseNaFaixa.multiply(ALIQUOTAS_INSS[i]));
            faixaAnterior = FAIXAS_INSS[i];
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /** IRRF simplificado: alíquota efetiva da faixa menos a parcela a deduzir, sobre a base já sem o INSS. */
    public static BigDecimal calcularIrrf(BigDecimal baseCalculo) {
        if (baseCalculo.compareTo(FAIXAS_IRRF[0]) <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        for (int i = 1; i < FAIXAS_IRRF.length; i++) {
            if (baseCalculo.compareTo(FAIXAS_IRRF[i]) <= 0) {
                return imposto(baseCalculo, ALIQUOTAS_IRRF[i], DEDUCOES_IRRF[i]);
            }
        }
        return imposto(baseCalculo, ALIQUOTA_IRRF_TOPO, DEDUCAO_IRRF_TOPO);
    }

    /** Vale-transporte: desconto de 6% do salário bruto (regra padrão da CLT). */
    public static BigDecimal calcularDescontoVt(BigDecimal salarioBruto) {
        return salarioBruto.multiply(ALIQUOTA_VT).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal imposto(BigDecimal base, BigDecimal aliquota, BigDecimal deducao) {
        return base.multiply(aliquota).subtract(deducao).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
