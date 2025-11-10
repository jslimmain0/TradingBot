package me.jslim.market;

import lombok.extern.slf4j.Slf4j;
import me.jslim.event.market.SecCandleEvent;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Objects;

@Slf4j
public record SecondsMarketData(String market, int unit) implements Market<SecCandleEvent> {
    public static SecondsMarketData of(String market, int unit) {
        return new SecondsMarketData(market, unit);
    }

    @Override
    public String name() {
        return "MARKET-SECONDS(" + market + ")";
    }

    @Override
    public Flux<SecCandleEvent> flux() {
        return Flux.interval(Duration.ofSeconds(1))
                .startWith(0L) // 구독 시작 시 즉시 첫 이벤트를 발생시킵니다.
                .onBackpressureDrop()
                .switchMap(t -> UpbitMarketClient.fetchSecondCandles(unit, market, 1).timeout(Duration.ofSeconds(5)))
                .map(arr -> arr.length > 0 ? arr[0] : null)
                .filter(Objects::nonNull)
                .doOnNext(candle -> log.trace("[MARKET-DATA] Fetched sec candle for {}: {}", market, candle)) // 초봉 데이터는 매우 빈번하므로 trace 레벨로 설정
                .retryWhen(Retry.backoff(10, Duration.ofMillis(200)).maxBackoff(Duration.ofSeconds(10))
                        .doBeforeRetry(retrySignal -> log.warn("[RETRY] Retrying to fetch sec candles for {}. Failure: {}", market, retrySignal.failure().getMessage())));
    }
}
