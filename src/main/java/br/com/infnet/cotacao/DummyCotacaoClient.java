package br.com.infnet.cotacao;

import java.util.Map;

public class DummyCotacaoClient implements CotacaoClient {
    @Override
    public Map<String,Double> getRates(String source){
        return Map.of(
                "BRL", 5.50
        );
    }
}
