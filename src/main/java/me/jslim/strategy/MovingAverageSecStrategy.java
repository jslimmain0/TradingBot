package me.jslim.strategy;

import lombok.extern.slf4j.Slf4j;
import me.jslim.event.market.SecCandleEvent;
import me.jslim.event.stragegy.SignalEvent;
import me.jslim.strategy.shared.MaCross;
import reactor.core.publisher.Flux;

@Slf4j
public record MovingAverageSecStrategy(String marketName, int shortPeriod,
                                       int longPeriod) implements Strategy<SecCandleEvent> {
    public static MovingAverageSecStrategy of(String marketName, int shortPeriod, int longPeriod) {
        return new MovingAverageSecStrategy(marketName, shortPeriod, longPeriod);
    }

    @Override
    public String name() {
        return "MA-CROSS-SEC(" + shortPeriod + "/" + longPeriod + ")";
    }

    @Override
    public Flux<SignalEvent> flux(Flux<SecCandleEvent> market) {
        // 이동평균
        MaCross ma = new MaCross(shortPeriod, longPeriod);
        return market
                .filter(secCandle -> marketName.equals(secCandle.market()))
                .handle((secCandle, sink) -> {
                    double price = secCandle.trade_price();
                    String marketName = secCandle.market();

                    ma.onPrice(price).ifPresent(sign -> {
                        // 포지션 확인
                        SignalEvent.PositionSide side = (sign > 0)
                                ? SignalEvent.PositionSide.LONG
                                : SignalEvent.PositionSide.NONE;

                        // 시그널 전송
                        sink.next(new SignalEvent(name(), marketName, side));
                    });
                });
    }
}
