package br.com.infnet.cotacao;

public class ExchangeRateService {

    private CotacaoClient client;

    public ExchangeRateService(CotacaoClient client) {
        this.client = client;
    }

    public double getRealIn(String source){
        Double brl = client.getRates(source).get("BRL");
        brl += 0.01;
        return brl;
    }
}
