package com.jasperRigters.tradingBot.market;

import com.jasperRigters.tradingBot.market.Market;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketRepository extends JpaRepository<Market, Long> {
    Market findByName(String name);

    Market findBySymbol(String symbol);
}