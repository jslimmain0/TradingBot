package me.jslim.application;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.jslim.application.config.BotConfig;
import me.jslim.application.reactive.ReactiveChannels;
import me.jslim.event.market.DayCandleEvent;
import me.jslim.event.market.SecCandleEvent;
import me.jslim.event.order.OrderEvent;
import me.jslim.event.stragegy.SignalEvent;
import me.jslim.market.DaysMarketData;
import me.jslim.market.SecondsMarketData;
import me.jslim.strategy.MovingAverageDaysStrategy;
import me.jslim.strategy.MovingAverageSecStrategy;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotMain {
    private final ReactiveChannels channels;
    private final AtomicReference<BotPositionState> pos = new AtomicReference<>(BotPositionState.NONE);

    public enum BotPositionState {
        NONE, // 초기 상태 혹은 매도한 상태(포지션 없음)
        LONG // 매수 상태(포지션 진입)
    }

    @PostConstruct
    public void init(){
        // bot 구성
        botConfigs().forEach(conf -> conf.register(channels));

        // 전략 시그널 이벤트 구독해서 현재 봇상태를 확인해 주문처리
        channels.signalFlux()
                .publishOn(Schedulers.newSingle("bot"))
                .doOnNext(signal -> {
                    log.info("[SIGNAL] Signal received: {}", signal);
                    if (signal.side() == SignalEvent.PositionSide.LONG && pos.get() == BotPositionState.NONE) {
                        log.info("[ACTION] Position is NONE. Received LONG signal. Emitting BUY order for {}.", signal.market());
                        pos.set(BotPositionState.LONG);
                        channels.emit(new OrderEvent(signal.market(), OrderEvent.OrderSide.BUY, 1.0));
                    } else if (signal.side() == SignalEvent.PositionSide.NONE && pos.get() == BotPositionState.LONG) {
                        log.info("[ACTION] Position is LONG. Received NONE signal. Emitting SELL order for {}.", signal.market());
                        pos.set(BotPositionState.NONE);
                        channels.emit(new OrderEvent(signal.market(), OrderEvent.OrderSide.SELL, 1.0));
                    } else {
                        log.debug("[IGNORE] Signal ignored. Current position: {}, Received signal: {}", pos.get(), signal.side());
                    }
                })
                .subscribe();


        // 주문 처리
        channels.orderFlux()
                .publishOn(Schedulers.newSingle("bot"))
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(order -> {
                    log.info("ORDER -> {} {}", order.market(), order.side());
                })
                .subscribe();
    }
    
    // 봇이 사용할 전략 설정들 임의 생성
    private List<BotConfig<?>> botConfigs(){
        // 비트코인 ma5/ma40 (초봉)
        BotConfig<SecCandleEvent> btc_ma5_ma40 = new BotConfig<>(
                SecondsMarketData.of("KRW-BTC", 1),
                MovingAverageSecStrategy.of("KRW-BTC", 5, 40)
        );
        // 이더리움 ma5/ma10 (일봉)
        BotConfig<DayCandleEvent> eth_ma5_ma20 = new BotConfig<>(
                DaysMarketData.of("KRW-ETH"),
                MovingAverageDaysStrategy.of("KRW-ETH", 5, 10)
        );

        return List.of(btc_ma5_ma40, eth_ma5_ma20);
    }
}
