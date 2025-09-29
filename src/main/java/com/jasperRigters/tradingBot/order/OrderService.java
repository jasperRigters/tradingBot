package com.jasperRigters.tradingBot.order;

import com.jasperRigters.tradingBot.bitvavo.BitvavoOutgoingOrderHandler;
import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.buyPoint.BuyPointRepository;
import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.market.UserMarketRepository;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import com.jasperRigters.tradingBot.user.User;
import com.jasperRigters.tradingBot.user.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final BitvavoOutgoingOrderHandler bitvavoOutgoingOrderHandler;
    private final UserRepository userRepository;
    private final UserMarketRepository userMarketRepository;
    private final BuyPointRepository buypointRepository;

    public OrderService(OrderRepository orderRepository, BitvavoOutgoingOrderHandler bitvavoOutgoingOrderHandler, UserRepository userRepository, UserMarketRepository userMarketRepository, BuyPointRepository buypointRepository) {
        this.orderRepository = orderRepository;
        this.bitvavoOutgoingOrderHandler = bitvavoOutgoingOrderHandler;
        this.userRepository = userRepository;
        this.userMarketRepository = userMarketRepository;
        this.buypointRepository = buypointRepository;
    }


    public void makeBuyOrder(BuyPoint buyPoint) {
        Order buyOrder = createBuyOrder(buyPoint);
        orderRepository.save(buyOrder);
        bitvavoOutgoingOrderHandler.makeBitvavoOrder(buyOrder);
    }

    public void buyOrderHasBeenFilled(Order order) {
        updateBalance(order);
        makeSellOrdersForFilledBuyOrder(order);
    }

    private void makeSellOrdersForFilledBuyOrder(Order order) {
        order.getBuyPoint().getSellPoints().forEach(sellPoint -> {
            Order sellOrder = createSellOrder(sellPoint);
            orderRepository.save(sellOrder);
            bitvavoOutgoingOrderHandler.makeBitvavoOrder(sellOrder);
        });
    }

    public void sellOrderHasBeenFilled(Order order) {
        updateBalance(order);
        reactivateOrder(order);
    }

    private void reactivateOrder(Order order) {
        if(order.getBuyPoint().getRepeatOnSell()){
            order.getBuyPoint().setActive(true);
            orderRepository.save(order);

            reactivateChildOrders(order);
        }
    }

    private void reactivateChildOrders(Order order) {
        Set<BuyPoint> childOrders = buypointRepository.findByParentBuyPointId(order.getId());

        childOrders.forEach(childOrder -> {
            childOrder.setActive(true);
            buypointRepository.save(childOrder);
        });
    }

    private Order createBuyOrder(BuyPoint buyPoint) {
        Order order = new Order();

        order.setAmount(buyPoint.getBuyAmount());
        order.setPrice(buyPoint.getBuyPrice());
        order.setSide("buy");
        order.setCreated(System.currentTimeMillis()/1000);
        order.setClientOrderId(generateUniqueClientOrderId(order));
        order.setCurrency(buyPoint.getUserMarket().getUser().getCurrency());
        order.setStatus("created");
        order.setMarket(buyPoint.getUserMarket().getMarket());
        order.setUser(buyPoint.getUserMarket().getUser());
        order.setBuyPoint(buyPoint);

        return order;
    }

    private Order createSellOrder(SellPoint sellpoint) {
        Order order = new Order();

        order.setAmount(sellpoint.getSellAmount());
        order.setPrice(determineSellPrice(sellpoint));
        order.setSide("sell");
        order.setCreated(System.currentTimeMillis()/1000);
        order.setClientOrderId(generateUniqueClientOrderId(order));
        order.setStatus("created");
        order.setMarket(sellpoint.getBuyPoint().getUserMarket().getMarket());
        order.setUser(sellpoint.getBuyPoint().getUserMarket().getUser());
        order.setSellPoint(sellpoint);

        return order;
    }

    public void updateBalance(Order order) {
        BigDecimal total = order.getAmount().multiply(order.getPrice());
        User user =  userRepository.findById(order.getUser().getId()).orElseThrow(); //TODO handle exception
        UserMarket userMarket = user.getUserMarkets().stream().filter(usermarket -> usermarket.getMarket().getId().equals(order.getMarket().getId())).findFirst().orElseThrow(); //TODO handle exception

        if(order.getSide().equals("buy")) {
            user.setAvailableBalance(
                    user.getAvailableBalance().subtract(
                            total.add(order.getFee())
                    )
            );
            userMarket.setTotalBuyAmount(userMarket.getTotalBuyAmount().add(order.getAmount()));
            userMarket.setTotalBuyPrice(userMarket.getTotalBuyPrice().add(total));

        } else if(order.getSide().equals("sell")) {
            user.setAvailableBalance(
                    user.getAvailableBalance().add(
                            total.subtract(order.getFee())
                    )
            );
            userMarket.setTotalSellAmount(userMarket.getTotalSellAmount().add(order.getAmount()));
            userMarket.setTotalSellPrice(userMarket.getTotalSellPrice().add(total));
        }

        user.setFeesPaid(user.getFeesPaid().add(order.getFee()));
        userMarketRepository.save(userMarket);
        userRepository.save(user);
    }

    public BigDecimal determineSellPrice(SellPoint sellpoint) {
        Optional<BigDecimal> sellPrice1 = Optional.ofNullable(sellpoint.getSellPrice());
        Optional<BigDecimal> profitPercent = Optional.ofNullable(sellpoint.getProfitPercent());

        Optional<BigDecimal> sellPrice2 = profitPercent.map(percent ->
                sellpoint.getBuyPoint().getBuyPrice().multiply(
                        percent.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP).add(BigDecimal.ONE)
                )
        );

        if (sellPrice1.isPresent() && sellPrice2.isPresent()) {
            return sellpoint.getTakeHighestNumber() ? sellPrice1.get().max(sellPrice2.get()) : sellPrice1.get().min(sellPrice2.get());
        } else {
            return sellPrice1.orElseGet(() -> sellPrice2.orElse(null)); // TODO handle the case where both are missing
        }
    }

    private String generateUniqueClientOrderId(Order order) {
        while (true) {
            String uuid = UUID.randomUUID().toString();
            boolean exists = orderRepository.findByMarketIdAndClientOrderId(order.getMarket().getId(), uuid).isPresent();
            if (!exists) {
                return uuid;
            }
        }
    }
}
