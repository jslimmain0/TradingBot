package me.jslim.event.stragegy;

public record SignalEvent(String strategyName, String market, PositionSide side) {
    public enum PositionSide {LONG, NONE}
}
