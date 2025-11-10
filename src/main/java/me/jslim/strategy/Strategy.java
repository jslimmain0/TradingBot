package me.jslim.strategy;

import me.jslim.event.stragegy.SignalEvent;
import reactor.core.publisher.Flux;

public interface Strategy<T> {
    String name();
    Flux<SignalEvent> flux(Flux<T> market);
}
