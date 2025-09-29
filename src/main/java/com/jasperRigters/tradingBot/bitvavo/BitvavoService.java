package com.jasperRigters.tradingBot.bitvavo;

import com.fasterxml.jackson.databind.JsonNode;
import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.market.MarketRepository;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BitvavoService {
    private static final Log logger = LogFactory.getLog(BitvavoService.class);

    private final MarketRepository marketRepository;


    public BitvavoService(MarketRepository marketRepository) {
        this.marketRepository = marketRepository;
    }

    @Transactional
   public void handleMarket(JsonNode jsonNode){
        Market newMarket = new Market();
        newMarket.setName((jsonNode.get("name")).asText());
        newMarket.setSymbol((jsonNode.get("symbol")).asText());
        newMarket.setDecimals(jsonNode.get("decimals").asInt());

       try {
           marketRepository.save(newMarket);
       } catch (DataIntegrityViolationException e) {
           throw new RuntimeException("Market with symbol " + newMarket.getSymbol() + " already exists.");
       }

   }
    @Transactional(readOnly = true)
    public List<String> getAllMarketPairs() {
        return marketRepository.findAll().stream()
                .map(this::getMarketPair)
                .collect(Collectors.toList());
    }

    public String getMarketPair(Market market){
        return market.getSymbol() + "-EUR";
    }

    @Transactional(readOnly = true)
    public Market getMarketFromBitvavoMarket(String market) {
        String symbol = market.replace("-EUR", "");
        return marketRepository.findBySymbol(symbol);
    }

}