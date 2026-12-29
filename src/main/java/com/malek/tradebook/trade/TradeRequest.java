package com.malek.tradebook.trade;


record TradeRequest(String symbol, Side side, int quantity, java.math.BigDecimal price, java.time.LocalDateTime tradeDate) {
    
}
