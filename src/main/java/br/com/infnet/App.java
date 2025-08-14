package br.com.infnet;

import br.com.infnet.model.Money;

import java.math.BigDecimal;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        Money brl = Money.of(12.3, "BRL");
        Money brl1 = Money.of(new BigDecimal("124.6545456"), "BRL");
    }
}
