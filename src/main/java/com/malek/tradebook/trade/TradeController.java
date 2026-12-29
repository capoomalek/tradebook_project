package com.malek.tradebook.trade;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/Portfolios/{id}/trades")
class TradeController {

    @GetMapping
    private ResponseEntity<List<Trade>> getTrades(String symbol, String side, Pageable pageable) {
        
        return ResponseEntity.ok(null);

    }
    
    
}
