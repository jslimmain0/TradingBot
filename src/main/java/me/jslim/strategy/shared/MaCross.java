package me.jslim.strategy.shared;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * 이동평균 교차 계산기.
 * 방향(sign)만 반환: +1=상향, -1=하향, 0=유지
 */
public final class MaCross {
    private final int sPeriod, lPeriod;
    private final Deque<Double> s = new ArrayDeque<>();
    private final Deque<Double> l = new ArrayDeque<>();
    private double sSum = 0d, lSum = 0d;
    private int prevSign = 0;
    private final double EPS;

    public MaCross(int shortPeriod, int longPeriod) { this(shortPeriod, longPeriod, 1e-9); }
    public MaCross(int shortPeriod, int longPeriod, double eps) {
        if (shortPeriod <= 0 || longPeriod <= 1 || shortPeriod >= longPeriod)
            throw new IllegalArgumentException("periods: 0 < short < long");
        this.sPeriod = shortPeriod; this.lPeriod = longPeriod; this.EPS = eps;
    }

    /** @return Optional.of(+1) = 상향, Optional.of(-1) = 하향, empty = 유지 */
    public Optional<Integer> onPrice(double p) {
        if (s.size() == sPeriod) sSum -= s.removeFirst();
        s.addLast(p); sSum += p;

        if (l.size() == lPeriod) lSum -= l.removeFirst();
        l.addLast(p); lSum += p;

        if (l.size() < lPeriod) return Optional.empty();

        double diff = (sSum / sPeriod) - (lSum / lPeriod);
        int sign = Math.abs(diff) < EPS ? 0 : (diff > 0 ? 1 : -1);
        if (sign == 0) return Optional.empty();

        Optional<Integer> out = Optional.empty();
        if (prevSign != 0 && sign != prevSign)
            out = Optional.of(sign); // +1 or -1

        prevSign = sign;
        return out;
    }
}
