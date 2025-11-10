package me.jslim.application.config;

import me.jslim.application.reactive.ReactiveChannels;
import me.jslim.market.Market;
import me.jslim.strategy.Strategy;

public record BotConfig<T>(Market<T> marketData, Strategy<T> strategy) {
    // 전략 등록
    public void register(ReactiveChannels channels) {
        strategy().flux(marketData().flux().share()) // 마켓 데이터는 공유
                .subscribe(channels::emit);
    }
}
