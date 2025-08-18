package br.com.infnet.cotacao;

import java.util.Map;

public interface CotacaoClient {
    Map<String, Double> getRates(String source);
}
