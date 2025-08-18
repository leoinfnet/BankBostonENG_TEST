package br.com.infnet.money;

import br.com.infnet.model.Money;
import net.jqwik.api.Property;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;

import static java.math.RoundingMode.HALF_EVEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoneyParamTest {
    @ParameterizedTest(name = "Valor Bruto \"{0}\" => Deveria aredondar para {1}")
    @CsvSource({
        "10.005,10.00",
        "10.015,10.02",
        "1.335,1.34",
        "2.675,2.68"

    })
    void criacao_deve_usar_hal_even(String bruto,String esperado){
        var m = Money.of(Double.parseDouble(bruto),"BRL");
        assertEquals(esperado,m.asBigDecimal().toPlainString());

    }
    @ParameterizedTest(name = "moedas \"{0}\" e \"{1}\" (conteudo igual) devem somar sem erro")
    @MethodSource("mesmasMoedas")
    void mesmaMoedaNaoDeveriaLancar(String c1, String c2){
        var m1 = Money.of(Double.parseDouble("10"),c1);
        var m2 = Money.of(Double.parseDouble("5"),c2);
        assertDoesNotThrow(() -> m1.add(m2));

    }
    static Stream<Arguments> mesmasMoedas(){
        return Stream.of(
                Arguments.of("BRL", new String("BRL")),
                Arguments.of("USD", new String("USD"))
        );
    }




}
