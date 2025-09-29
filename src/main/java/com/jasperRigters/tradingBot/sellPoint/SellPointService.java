package com.jasperRigters.tradingBot.sellPoint;

import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SellPointService {

    private final SellPointRepository sellPointRepository;

    public SellPointService(SellPointRepository sellPointRepository) {
        this.sellPointRepository = sellPointRepository;
    }

    public SellPoint createSellPoint(BuyPoint buyPoint, BigDecimal sellAmount, BigDecimal sellPrice, BigDecimal profitPercent, Boolean takeHighestNumber) {
        SellPoint sellPoint = new SellPoint();
        sellPoint.setBuyPoint(buyPoint);
        sellPoint.setSellAmount(sellAmount);
        sellPoint.setSellPrice(sellPrice);
        sellPoint.setProfitPercent(profitPercent);
        sellPoint.setTakeHighestNumber(takeHighestNumber);

        sellPointRepository.save(sellPoint);

        return sellPoint;
    }

    public SellPoint createSellPoint(BuyPoint buyPoint, BigDecimal sellAmount, BigDecimal sellPrice, BigDecimal profitPercent) {
        SellPoint sellPoint = new SellPoint();
        sellPoint.setBuyPoint(buyPoint);
        sellPoint.setSellAmount(sellAmount);
        sellPoint.setSellPrice(sellPrice);
        sellPoint.setProfitPercent(profitPercent);

        sellPointRepository.save(sellPoint);

        return sellPoint;
    }
}
