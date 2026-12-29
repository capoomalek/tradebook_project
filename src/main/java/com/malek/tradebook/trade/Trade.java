package com.malek.tradebook.trade;


record Trade(String symbol, Side side, int quantity, java.math.BigDecimal price, java.time.LocalDateTime tradeDate) {
    
}
