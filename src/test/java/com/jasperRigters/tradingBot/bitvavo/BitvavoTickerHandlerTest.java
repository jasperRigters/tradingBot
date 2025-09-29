package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;
import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.buyPoint.BuyPointService;
import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.market.UserMarket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class BitvavoTickerHandlerTest {

    @Mock
    private BuyPointService buyPointService;

    @Mock
    private BitvavoService bitvavoService;

    @InjectMocks
    private BitvavoTickerHandler bitvavoTickerHandler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindBuypointsThatHaveBeenHit() {
        // Setup test data
        BitvavoTickDTO tick = new BitvavoTickDTO();
        tick.setMarket("TEST-MARKET");
        tick.setBestAsk("151");

        Market market = new Market();
        UserMarket userMarket = new UserMarket();
        Set<BuyPoint> buyPoints = new HashSet<>();

        BuyPoint buyPoint1 = new BuyPoint();
        buyPoint1.setBuyPrice(new BigDecimal("100"));
        buyPoint1.setActive(true);

        BuyPoint buyPoint2 = new BuyPoint();
        buyPoint2.setBuyPrice(new BigDecimal("200"));
        buyPoint2.setActive(true);

        BuyPoint buyPoint3 = new BuyPoint();
        buyPoint3.setBuyPrice(new BigDecimal("150"));
        buyPoint3.setActive(false);

        buyPoints.add(buyPoint1);
        buyPoints.add(buyPoint2);
        buyPoints.add(buyPoint3);
        userMarket.setBuyPoints(buyPoints);
        market.setUserMarkets(Set.of(userMarket));

        when(bitvavoService.getMarketFromBitvavoMarket("TEST-MARKET")).thenReturn(market);

        // Invoke the method under test
        List<BuyPoint> result = bitvavoTickerHandler.findBuypointsThatHaveBeenHit(tick);

        // Assertions
        assertEquals(1, result.size(), "Expected to find only one matching buy point.");
        assertEquals(new BigDecimal("100"), result.get(0).getBuyPrice(), "The matching buy point should have a buy price of 100.");
    }
}
