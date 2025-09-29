package com.jasperRigters.tradingBot.buyPoint;

import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.market.MarketRepository;
import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.market.UserMarketService;
import com.jasperRigters.tradingBot.order.OrderService;
import com.jasperRigters.tradingBot.user.User;
import com.jasperRigters.tradingBot.user.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class BuyPointService {

    private final OrderService orderService;
    private final BuyPointRepository buypointRepository;
    private final UserMarketService userMarketService;
    private final UserRepository userRepository;
    private final MarketRepository marketRepository;

    public BuyPointService(OrderService orderService, BuyPointRepository buypointRepository, UserMarketService userMarketService,
                           UserRepository userRepository,
                           MarketRepository marketRepository) {
        this.orderService = orderService;
        this.buypointRepository = buypointRepository;
        this.userMarketService = userMarketService;
        this.userRepository = userRepository;
        this.marketRepository = marketRepository;
    }

    public void createBuyPoint(BuyPointDTO buyPointDTO) {
        User user = userRepository.findById(buyPointDTO.getUserId()).orElseThrow();
        Market market = marketRepository.findById(buyPointDTO.getMarketId()).orElseThrow();
        UserMarket userMarket = userMarketService.findUserMarket(user, market);

        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setUserMarket(userMarket);
        buyPoint.setBuyAmount(buyPointDTO.getBuyAmount());
        buyPoint.setBuyPrice(buyPointDTO.getBuyPrice());
        buyPoint.setRepeatOnSell(buyPointDTO.getRepeatOnSell());
        buyPoint.setSellPoints(buyPointDTO.getSellPoints());

        BuyPoint savedBuyPoint = buypointRepository.save(buyPoint);

        if (buyPointDTO.getBuyPoints() != null) {
            buyPointDTO.getBuyPoints().forEach(childBuyPointDTO -> {
                BuyPoint childBuyPoint = new BuyPoint();

                childBuyPoint.setUserMarket(userMarket);
                childBuyPoint.setBuyAmount(childBuyPointDTO.getBuyAmount());
                childBuyPoint.setBuyPrice(childBuyPointDTO.getBuyPrice());
                childBuyPoint.setRepeatOnSell(childBuyPointDTO.getRepeatOnSell());
                childBuyPoint.setSellPoints(childBuyPointDTO.getSellPoints());
                childBuyPoint.setParentBuyPoint(savedBuyPoint);

                buypointRepository.save(childBuyPoint);
            });
        }
    }

    public void buyPointHasBeenHit(BuyPoint buyPoint) {
        if (sufficientFundsAvailable(buyPoint)) {
            deactivateBuyPoint(buyPoint);
            orderService.makeBuyOrder(buyPoint);
        }
    }

    public void activateBuyPoint(BuyPoint buyPoint) {
        buyPoint.setActive(true);
        buypointRepository.save(buyPoint);
    }

    private void deactivateBuyPoint(BuyPoint buyPoint) {
        buyPoint.setActive(false);
        buypointRepository.save(buyPoint);
    }

    private boolean sufficientFundsAvailable(BuyPoint buyPoint) {
        return buyPoint.getUserMarket().getUser().getAvailableBalance()
            .subtract(
                    buyPoint.getBuyAmount().multiply(buyPoint.getBuyPrice()))
            .compareTo(BigDecimal.ZERO) >= 0;
    }
}
