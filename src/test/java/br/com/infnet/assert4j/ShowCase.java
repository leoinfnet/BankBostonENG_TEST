package br.com.infnet.assert4j;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.time.LocalDate.now;
import static org.assertj.core.api.Assertions.*;

public class ShowCase {
    @Test
    void numerosBasicos(){
        int valor = 10;
        assertThat(valor)
                .isPositive()
                .isGreaterThan(5)
                .isLessThanOrEqualTo(10);

    }
    @Test
    void StringsBasicas(){
        String nome = "BankBoston";
        assertThat(nome)
                .startsWith("Bank")
                .endsWith("on")
                .contains("Bank")
                .hasSize(10)
                .isEqualToIgnoringCase("banKBoston");
    }
    @Test
    void listas(){
        var moedas = List.of("USD", "BRL", "EUR");
        assertThat(moedas)
                .hasSize(3)
                .contains("USD","EUR")
                .doesNotContain("JPY")
                .allSatisfy(m -> assertThat(m).hasSize(3));
    }
    @Test
    void maps(){
        var contas = Map.of("Alice", 1000,
                "Bob", 500);
        assertThat(contas)
                .containsKey("Alice")
                .containsEntry("Bob",500)
                .doesNotContainKey("Carol");
    }
    @Test
    void datas(){
        LocalDate hoje = now();
        LocalDate ontem = hoje.minusDays(1);
        assertThat(hoje)
                .isAfter(ontem)
                .isBeforeOrEqualTo(now());

    }
    @Test
    public void excecoes(){
        assertThatThrownBy(() -> {
            throw new IllegalArgumentException("Valor Invalido");

        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalido");

    }
    @Test
    public void Naoexcecoes(){
        assertThatCode(() -> {
            int a = 1 + 1;

        }).doesNotThrowAnyException();



    }
}
