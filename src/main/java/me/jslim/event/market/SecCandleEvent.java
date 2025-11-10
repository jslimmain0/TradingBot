package me.jslim.event.market;

public record SecCandleEvent(
        String market,
        String candle_date_time_utc,
        String candle_date_time_kst,
        double opening_price,
        double high_price,
        double low_price,
        double trade_price,
        long timestamp,
        double candle_acc_trade_price,
        double candle_acc_trade_volume,
        double prev_closing_price,
        double change_price,
        double change_rate,
        int unit
) {
}
