package me.jslim.strategy;

import lombok.extern.slf4j.Slf4j;
import me.jslim.event.market.DayCandleEvent;
import me.jslim.event.stragegy.SignalEvent;
import me.jslim.strategy.shared.MaCross;
import reactor.core.publisher.Flux;

@Slf4j
public record MovingAverageDaysStrategy(String marketName, int shortPeriod,
                                        int longPeriod) implements Strategy<DayCandleEvent> {
    public static MovingAverageDaysStrategy of(String marketName, int shortPeriod, int longPeriod) {
        return new MovingAverageDaysStrategy(marketName, shortPeriod, longPeriod);
    }

    @Override
    public String name() {
        return "MA-CROSS-DAYS(" + shortPeriod + "/" + longPeriod + ")";
    }

    @Override
    public Flux<SignalEvent> flux(Flux<DayCandleEvent> market) {
        MaCross ma = new MaCross(shortPeriod, longPeriod);
        return market
                .filter(dayCandle -> marketName.equals(dayCandle.market()))
                .handle((dayCandle, sink) -> {
                    double price = dayCandle.trade_price();
                    String marketName = dayCandle.market();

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
