package br.com.infnet.money;

import br.com.infnet.model.Money;
import net.jqwik.api.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

import static java.math.RoundingMode.HALF_DOWN;
import static java.math.RoundingMode.HALF_EVEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

public class MoneyTestProperties {
    @Provide
    Arbitrary<String> moeda(){
        return Arbitraries.strings()
                .alpha().ofLength(3)
                .map(String::toUpperCase);
    }
    @Provide
    Arbitrary<BigDecimal> valores2Casas(){
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("-100000"), new BigDecimal("100000"))
                .map(bd -> bd.setScale(2, HALF_EVEN));

    }
    @Provide
    Arbitrary<BigDecimal> valores3Casas(){
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("-100000"), new BigDecimal("100000"))
                .map(bd -> bd.setScale(3, HALF_EVEN));

    }
    @Provide
    Arbitrary<BigDecimal> valoresHalfEvenCriticos(){
        return Arbitraries.of(
                new BigDecimal("10.005"),
                new BigDecimal("10.015"),
                new BigDecimal("1.335"),
                new BigDecimal("2.675")
        );
    }
    @Property(seed = "7853146684788994474")
    void somaEhComutativa(@ForAll("valores2Casas") BigDecimal a,
                          @ForAll("valores2Casas") BigDecimal b ,
                          @ForAll("moeda") String cur){
        System.out.println(a + "| " + b);
        var x = Money.of(a,cur);
        var y = Money.of(b,cur);

        assertThat(x.add(y).asBigDecimal())
                .isEqualByComparingTo(y.add(x).asBigDecimal());
    }
    @Property(tries = 10_000)
    void zeroEhIdentidadeNaSoma(@ForAll("valores2Casas") BigDecimal a,
                                @ForAll("moeda") String cur){
        var x =  Money.of(a, cur);
        var zero = Money.of(BigDecimal.ZERO,cur);
        assertThat(x.add(zero).asBigDecimal())
                .isEqualByComparingTo(x.asBigDecimal());
    }
    @Property
    void mesmaMoedaNaoDeveQuebrar(
            @ForAll("valores2Casas") BigDecimal a,
            @ForAll("valores2Casas") BigDecimal b
    ){
        String c1 = new String("BRL");
        String c2 = new String("BRL");
        var x = Money.of(a,c1);
        var y = Money.of(b,c2);
        assertThatCode(() -> x.add(y))
                .doesNotThrowAnyException();
    }
    @Property
    void criacaoDEveriaUsarHalfEven(@ForAll("valoresHalfEvenCriticos")BigDecimal bruto){
        System.out.println(bruto);
        var brl = Money.of(bruto, "BRL");
        BigDecimal esperado = bruto.setScale(2, HALF_EVEN);
        assertThat(brl.asBigDecimal()).isEqualTo(esperado);
    }
    @Property
    void criacaoDeveriaUsarHAlfEven2(@ForAll("valoresCriticos") BigDecimal bruto){
        var brl = Money.of(bruto, "BRL");
        System.out.println(bruto);
        BigDecimal esperado = bruto.setScale(2, HALF_EVEN);
        assertThat(brl.asBigDecimal()).isEqualTo(esperado);

    }

    @Provide
    Arbitrary<BigDecimal> valoresCriticos(){
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("1.00"), new BigDecimal("20.00"))
                .ofScale(3)
                .filter(v -> v.remainder(new BigDecimal("0.01"))
                        .compareTo(new BigDecimal("0.005")) == 0 );

    }



}
