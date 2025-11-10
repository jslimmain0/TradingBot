package me.jslim.market;

import me.jslim.event.market.DayCandleEvent;
import me.jslim.event.market.SecCandleEvent;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

public class UpbitMarketClient {
    private static  final WebClient web = WebClient.builder()
            .baseUrl("https://api.upbit.com")
            .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
            .build();

    public static Mono<DayCandleEvent[]> fetchDayCandles(String market, int count) {
        return web.get()
                .uri(uri -> uri.path("/v1/candles/days")
                        .queryParam("market", market)
                        .queryParam("count", count)
                        .build())
                .retrieve()
                .bodyToMono(DayCandleEvent[].class);
    }

    public static Mono<SecCandleEvent[]> fetchSecondCandles(int unit, String market, int count) {
        return web.get()
                .uri(uri -> uri.path("/v1/candles/seconds")
                        .queryParam("market", market)
                        .queryParam("count", count)
                        .build(unit))
                .retrieve()
                .bodyToMono(SecCandleEvent[].class);
    }
}
