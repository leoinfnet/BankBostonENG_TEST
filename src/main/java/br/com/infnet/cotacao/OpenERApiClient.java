package br.com.infnet.cotacao;

import com.google.gson.Gson;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.Map;

public class OpenERApiClient implements CotacaoClient {
    private static final String BASE_URL = "https://open.er-api.com/v6/latest/";
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    @Override
    public Map<String,Double> getRates(String source){
        String url = BASE_URL.concat(source);
        try {
            var request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200) {
                throw new RuntimeException("HTTP" + response.statusCode());
            }
            RatesResponse responseRates = gson.fromJson(response.body(), RatesResponse.class);
            if(responseRates.rates == null || responseRates.rates.isEmpty()){
                return Collections.emptyMap();
            }
            return Map.copyOf(responseRates.rates);
        }catch (Exception ex){
            throw new RuntimeException("Erro ao consultar api", ex);
        }
    }

    public RatesResponse getWithOkHttp(String source){
        String url = BASE_URL.concat(source);

        OkHttpClient client = new OkHttpClient();
        try(Response response = client.newCall(getRequest(url)).execute()) {
            return  gson.fromJson(response.body().string(), RatesResponse.class);
        } catch (IOException e) {
            throw new RuntimeException("ERRO AO BUSCAR COTACAO:",e);
        }
    }

    private static Request getRequest(String url) {
        return new Request.Builder()
                .url(url).build();
    }

    private static class RatesResponse{
        Map<String,Double> rates;
    }
}
