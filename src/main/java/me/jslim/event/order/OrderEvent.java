package me.jslim.event.order;

public record OrderEvent(String market, OrderSide side, double quantity) {
    public enum OrderSide {BUY, SELL}
}
