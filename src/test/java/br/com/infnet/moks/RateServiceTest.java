package br.com.infnet.moks;

import br.com.infnet.cotacao.CotacaoClient;
import br.com.infnet.cotacao.ExchangeRateService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class RateServiceTest {
    @Test
    void retornaCotacaoUsandoMockDoClient(){
        CotacaoClient mock = mock(CotacaoClient.class);
        when(mock.getRates("USD"))
                .thenReturn(Map.of("BRL",5.50, "EUR", 0.92));
        ExchangeRateService service = new ExchangeRateService(mock);
        double brl = service.getRealIn("USD");
        assertThat(brl).isEqualTo(5.51);
        verify(mock, times(1)).getRates("USD");
        verifyNoMoreInteractions(mock);
    }
    @Test
    void lancaExceptQuandoNaoTemBRLNoRetorno(){
        CotacaoClient mock = mock(CotacaoClient.class);
        when(mock.getRates("USD"))
                .thenReturn(Map.of("EUR", 1.92));
        ExchangeRateService service = new ExchangeRateService(mock);
        assertThatThrownBy(() -> {
            service.getRealIn("USD");

        }).isInstanceOf(NullPointerException.class);

        verify(mock).getRates("USD");
        verifyNoMoreInteractions(mock);
    }

}
