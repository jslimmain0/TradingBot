package me.jslim.market;

import lombok.extern.slf4j.Slf4j;
import me.jslim.event.market.DayCandleEvent;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Objects;

@Slf4j
public record DaysMarketData(String market) implements Market<DayCandleEvent> {
    public static DaysMarketData of(String market) {
        return new DaysMarketData(market);
    }

    @Override
    public String name() {
        return "MARKET-DAYS(" + market + ")";
    }

    @Override
    public Flux<DayCandleEvent> flux() {
        return Flux.interval(Duration.ofDays(1))
                .startWith(0L) // 구독 시작 시 즉시 첫 이벤트를 발생시킵니다.
                .onBackpressureDrop()
                .switchMap(t -> UpbitMarketClient.fetchDayCandles(market, 1).timeout(Duration.ofSeconds(5)))
                .map(arr -> arr.length > 0 ? arr[0] : null)
                .filter(Objects::nonNull)
                .doOnNext(candle -> log.debug("[MARKET-DATA] Fetched day candle for {}: {}", market, candle))
                .retryWhen(Retry.backoff(10, Duration.ofMillis(200)).maxBackoff(Duration.ofSeconds(10))
                        .doBeforeRetry(retrySignal -> log.warn("[RETRY] Retrying to fetch day candles for {}. Failure: {}", market, retrySignal.failure().getMessage())));
    }
}
