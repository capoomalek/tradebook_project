package com.malek.tradebook.trade;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import  tools.jackson.databind.exc.InvalidFormatException;
@JsonTest
public class TradeRequestJsonTest {
    @Autowired 
    private JacksonTester<TradeRequest> json;

    @Test
    void tradeDeserializationTest() throws IOException {
        String content = """
                {
                    "symbol": "AAPL",
                    "side" : "BUY",
                    "quantity": 10,
                    "price": 100,
                    "tradeDate": "2026-12-01T10:00:00"
                }
                """;
              
        TradeRequest request = json.parseObject(content);

        assertThat(request.symbol()).isEqualTo("AAPL");
        assertThat(request.side()).isEqualTo(Side.BUY);
        assertThat(request.quantity()).isEqualTo(10);
        assertThat(request.price()).isEqualByComparingTo("100");
        assertThat(request.tradeDate()).isEqualTo(LocalDateTime.of(2026, 12, 1, 10, 0));
            


        
    }

    @Test
    void shouldRejectUnknownSideTest() throws IOException{
        String invalidContent = """
            {
                    "symbol": "AAPL",
                    "side" : "HOLD",
                    "quantity": 10,
                    "price": 100,
                    "tradeDate": "2026-12-01T10:00:00"
            }
        """;  

        assertThatThrownBy(() -> json.parseObject(invalidContent))
            .isInstanceOf(InvalidFormatException.class);
    }
    
}
