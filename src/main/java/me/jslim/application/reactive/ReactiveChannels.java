package me.jslim.application.reactive;

import me.jslim.event.order.OrderEvent;
import me.jslim.event.stragegy.SignalEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class ReactiveChannels {
    private final Sinks.Many<SignalEvent> signals = Sinks.many().multicast().onBackpressureBuffer(256, false);
    private final Sinks.Many<OrderEvent> orders = Sinks.many().multicast().onBackpressureBuffer(256, false);

    public void emit(SignalEvent e) {
        signals.tryEmitNext(e);
    }

    public void emit(OrderEvent e) {
        orders.tryEmitNext(e);
    }

    public Flux<SignalEvent> signalFlux() {
        return signals.asFlux();
    }

    public Flux<OrderEvent> orderFlux() {
        return orders.asFlux();
    }
}
