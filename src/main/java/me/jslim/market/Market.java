package me.jslim.market;

import reactor.core.publisher.Flux;

public interface Market<T> {
    String name();
    Flux<T> flux();
}
