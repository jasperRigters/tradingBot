package com.jasperRigters.tradingBot.order;

import com.jasperRigters.tradingBot.bitvavo.BitvavoOutgoingOrderHandler;
import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.market.UserMarketRepository;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import com.jasperRigters.tradingBot.user.User;
import com.jasperRigters.tradingBot.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private BitvavoOutgoingOrderHandler bitvavoOutgoingOrderHandler;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMarketRepository userMarketRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void updateBalanceForBuyOrder() {
        //If
        User user = new User();
        user.setId(1L);
        user.setAvailableBalance(new BigDecimal("1002.5"));
        user.setFeesPaid(new BigDecimal("2.5"));

        Market market = new Market();
        market.setId(1L);

        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);
        userMarket.setTotalBuyAmount(new BigDecimal("100"));
        userMarket.setTotalBuyPrice(new BigDecimal("1000"));

        user.setUserMarkets(Set.of(userMarket));

        Order order = new Order();
        order.setAmount(new BigDecimal("10"));
        order.setPrice(new BigDecimal("100"));
        order.setFee(new BigDecimal("2.5"));
        order.setSide("buy");

        order.setUser(user);
        order.setMarket(market);

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        //When
        orderService.updateBalance(order);

        //Then
        BigDecimal expectedBalance = new BigDecimal("0").setScale(1);
        BigDecimal actualBalance = user.getAvailableBalance().setScale(1);

        assertEquals(expectedBalance, actualBalance, "The available balance should be 0");

        BigDecimal expectedTotalBuyAmount = new BigDecimal("110").setScale(1);
        BigDecimal actualTotalBuyAmount = userMarket.getTotalBuyAmount().setScale(1);

        assertEquals(expectedTotalBuyAmount, actualTotalBuyAmount, "The total buy amount should be 110");

        BigDecimal expectedTotalBuyPrice = new BigDecimal("2000").setScale(1);
        BigDecimal actualTotalBuyPrice = userMarket.getTotalBuyPrice().setScale(1);

        assertEquals(expectedTotalBuyPrice, actualTotalBuyPrice, "The total buy price should be 2000");

        BigDecimal expectedFeesPaid = new BigDecimal("5.0");
        BigDecimal actualFeesPaid = user.getFeesPaid();

        assertEquals(expectedFeesPaid, actualFeesPaid, "The total fees paid should be 5");
    }

    @Test
    void updateBalanceForSellOrder() {
        //If
        User user = new User();
        user.setId(1L);
        user.setAvailableBalance(new BigDecimal("2.5"));
        user.setFeesPaid(new BigDecimal("2.5"));

        Market market = new Market();
        market.setId(1L);

        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);
        userMarket.setTotalSellAmount(new BigDecimal("100"));
        userMarket.setTotalSellPrice(new BigDecimal("1000"));

        user.setUserMarkets(Set.of(userMarket));

        Order order = new Order();
        order.setAmount(new BigDecimal("10"));
        order.setPrice(new BigDecimal("100"));
        order.setFee(new BigDecimal("2.5"));
        order.setSide("sell");

        order.setUser(user);
        order.setMarket(market);

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        //When
        orderService.updateBalance(order);

        //Then
        BigDecimal expectedBalance = new BigDecimal("1000").setScale(1);
        BigDecimal actualBalance = user.getAvailableBalance().setScale(1);

        assertEquals(expectedBalance, actualBalance, "The available balance should be 1000");

        BigDecimal expectedTotalSellAmount = new BigDecimal("110").setScale(1);
        BigDecimal actualTotalSellAmount = userMarket.getTotalSellAmount().setScale(1);

        assertEquals(expectedTotalSellAmount, actualTotalSellAmount, "The total buy amount should be 110");

        BigDecimal expectedTotalSellPrice = new BigDecimal("2000").setScale(1);
        BigDecimal actualTotalSellPrice = userMarket.getTotalSellPrice().setScale(1);

        assertEquals(expectedTotalSellPrice, actualTotalSellPrice, "The total buy price should be 2000");

        BigDecimal expectedFeesPaid = new BigDecimal("5.0");
        BigDecimal actualFeesPaid = user.getFeesPaid();

        assertEquals(expectedFeesPaid, actualFeesPaid, "The total fees paid should be 5");
    }

    @Test
    void determineSellPriceTakesProfitPercentWhenHigher() {
        //If
        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyPrice(new BigDecimal("100"));
        SellPoint sellPoint = new SellPoint();

        sellPoint.setBuyPoint(buyPoint);
        sellPoint.setProfitPercent(new BigDecimal("10"));
        sellPoint.setSellPrice(new BigDecimal("109.9"));
        sellPoint.setTakeHighestNumber(true);

        buyPoint.setSellPoints(Set.of(sellPoint));

        BigDecimal expectedSellPrice = new BigDecimal("110.00");
        BigDecimal actualSellPrice = orderService.determineSellPrice(sellPoint);
        assertEquals(expectedSellPrice, actualSellPrice, "The sell price should be 110");
    }

    @Test
    void determineSellPriceTakesSellPriceWhenHigher() {
        //If
        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyPrice(new BigDecimal("100"));
        SellPoint sellPoint = new SellPoint();

        sellPoint.setBuyPoint(buyPoint);
        sellPoint.setProfitPercent(new BigDecimal("9.9"));
        sellPoint.setSellPrice(new BigDecimal("110"));
        sellPoint.setTakeHighestNumber(true);

        buyPoint.setSellPoints(Set.of(sellPoint));

        BigDecimal expectedSellPrice = new BigDecimal("110");
        BigDecimal actualSellPrice = orderService.determineSellPrice(sellPoint);
        assertEquals(expectedSellPrice, actualSellPrice, "The sell price should be 110");
    }

    @Test
    void determineSellPriceTakesProfitPercentNoSellPriceExists() {
        //If
        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyPrice(new BigDecimal("100"));
        SellPoint sellPoint = new SellPoint();

        sellPoint.setBuyPoint(buyPoint);
        sellPoint.setProfitPercent(new BigDecimal("10"));
        sellPoint.setTakeHighestNumber(true);

        buyPoint.setSellPoints(Set.of(sellPoint));

        BigDecimal expectedSellPrice = new BigDecimal("110.00");
        BigDecimal actualSellPrice = orderService.determineSellPrice(sellPoint);
        assertEquals(expectedSellPrice, actualSellPrice, "The sell price should be 110");
    }

    @Test
    void determineSellPriceTakesSellPriceIfNoProfitPercentExists() {
        //If
        SellPoint sellPoint = new SellPoint();

        sellPoint.setSellPrice(new BigDecimal("110"));
        sellPoint.setTakeHighestNumber(true);

        BigDecimal expectedSellPrice = new BigDecimal("110");
        BigDecimal actualSellPrice = orderService.determineSellPrice(sellPoint);
        assertEquals(expectedSellPrice, actualSellPrice, "The sell price should be 110");
    }
}
