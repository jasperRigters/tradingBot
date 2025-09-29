package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;
import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.buyPoint.BuyPointService;
import com.jasperRigters.tradingBot.market.Market;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BitvavoTickerHandler {
    private static final Log logger = LogFactory.getLog(BitvavoTickerHandler.class);

    private final BuyPointService buyPointService;
    private final BitvavoService bitvavoService;

    public BitvavoTickerHandler(BuyPointService buyPointService, BitvavoService bitvavoService) {
        this.buyPointService = buyPointService;
        this.bitvavoService = bitvavoService;
    }

    public void processTick(BitvavoTickDTO tick) {
        if (tick.getBestAsk() == null || tick.getBestAsk().isEmpty()) {
            return; // No action if bestAsk is null or empty
        }

        List<BuyPoint> matchingBuyPoints = findBuypointsThatHaveBeenHit(tick);
        logBuypointsThatHaveBeenHit(matchingBuyPoints);

        matchingBuyPoints.forEach(buyPointService::buyPointHasBeenHit);
    }

    private void logBuypointsThatHaveBeenHit(List<BuyPoint> matchingBuyPoints) {
        matchingBuyPoints.forEach(buyPoint -> logger.info(
            "Buypoint has been hit for user: " + buyPoint.getUserMarket().getUser().getName() +
                    " and market: " + buyPoint.getUserMarket().getMarket().getName() +
                    "at price: " + buyPoint.getBuyPrice() + " and amount: " + buyPoint.getBuyPrice()
            )
        );
    }

    public List<BuyPoint> findBuypointsThatHaveBeenHit(BitvavoTickDTO tick) {
        BigDecimal ask = convertToBigDecimal(tick.getBestAsk());
        Market market = bitvavoService.getMarketFromBitvavoMarket(tick.getMarket());

        return market.getUserMarkets().stream()
                .flatMap(userMarket -> userMarket.getBuyPoints().stream())
                .filter(buyPoint -> buyPoint.getBuyPrice().compareTo(ask) <= 0)
                .filter(BuyPoint::getActive)
                .toList();
    }

    private BigDecimal convertToBigDecimal(String value) throws NumberFormatException {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            logger.error("Error converting bestAsk to BigDecimal: " + e.getMessage());
        }
        return null;
    }
}
