package com.jasperRigters.tradingBot.buyPoint;

import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.market.MarketRepository;
import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.market.UserMarketService;
import com.jasperRigters.tradingBot.order.OrderService;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import com.jasperRigters.tradingBot.user.User;
import com.jasperRigters.tradingBot.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BuyPointServiceTest {

    @Captor
    private ArgumentCaptor<BuyPoint> buyPointCaptor;

    @Mock
    private OrderService orderService;

    @Mock
    private BuyPointRepository buypointRepository;

    @Mock
    private UserMarketService userMarketService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MarketRepository marketRepository;

    @InjectMocks
    private BuyPointService buyPointService;

    @Test
    void createBuyPoint() {
        //If
        Long userId = 1L;
        Long marketId = 1L;
        BigDecimal buyAmount = new BigDecimal("10");
        BigDecimal buyPrice = new BigDecimal("100");
        Boolean repeatOnSell = true;

        User user = mock(User.class);
        Market market = mock(Market.class);
        UserMarket userMarket = mock(UserMarket.class);

        SellPoint sellPoint = new SellPoint();
        sellPoint.setSellAmount(new BigDecimal("10"));
        sellPoint.setSellPrice(new BigDecimal("105"));
        sellPoint.setProfitPercent(new BigDecimal("5"));
        sellPoint.setTakeHighestNumber(true);

        BuyPointDTO buyPoint1 = new BuyPointDTO();
        buyPoint1.setBuyAmount(new BigDecimal("1"));
        buyPoint1.setBuyPrice(new BigDecimal("99"));
        buyPoint1.setUserId(userId);
        buyPoint1.setMarketId(marketId);

        SellPoint sellPoint11 = new SellPoint();
        sellPoint11.setSellAmount(new BigDecimal("0.5"));
        sellPoint11.setSellPrice(new BigDecimal("105"));
        sellPoint11.setProfitPercent(new BigDecimal("5"));
        sellPoint11.setTakeHighestNumber(true);

        SellPoint sellPoint12 = new SellPoint();
        sellPoint12.setSellAmount(new BigDecimal("0.5"));
        sellPoint12.setSellPrice(new BigDecimal("107"));
        sellPoint12.setProfitPercent(new BigDecimal("7"));
        sellPoint12.setTakeHighestNumber(false);

        buyPoint1.setSellPoints(Set.of(sellPoint11, sellPoint12));

        BuyPointDTO buyPoint2 = new BuyPointDTO();
        buyPoint2.setBuyAmount(new BigDecimal("1"));
        buyPoint2.setBuyPrice(new BigDecimal("98"));
        buyPoint2.setUserId(userId);
        buyPoint2.setMarketId(marketId);

        SellPoint sellPoint21 = new SellPoint();
        sellPoint21.setSellAmount(new BigDecimal("0.5"));
        sellPoint21.setSellPrice(new BigDecimal("105"));
        sellPoint21.setProfitPercent(new BigDecimal("5"));
        sellPoint21.setTakeHighestNumber(false);

        SellPoint sellPoint22 = new SellPoint();
        sellPoint22.setSellAmount(new BigDecimal("0.5"));
        sellPoint22.setSellPrice(new BigDecimal("107"));
        sellPoint22.setProfitPercent(new BigDecimal("7"));
        sellPoint22.setTakeHighestNumber(true);

        buyPoint2.setSellPoints(Set.of(sellPoint21, sellPoint22));

        Set<BuyPointDTO> buyPoints = Set.of(buyPoint1, buyPoint2);
        Set<SellPoint> sellPoints = Set.of(sellPoint);


        BuyPointDTO dto = new BuyPointDTO();
        dto.setUserId(userId);
        dto.setMarketId(marketId);
        dto.setBuyAmount(new BigDecimal("10"));
        dto.setBuyPrice(new BigDecimal("100"));
        dto.setRepeatOnSell(true);
        dto.setSellPoints(sellPoints);
        dto.setBuyPoints(buyPoints);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(marketRepository.findById(marketId)).thenReturn(Optional.of(market));
        when(userMarketService.findUserMarket(user, market)).thenReturn(userMarket);

        //When
        buyPointService.createBuyPoint(dto);


        verify(buypointRepository, times(3)).save(buyPointCaptor.capture());
        List<BuyPoint> capturedBuyPoints = buyPointCaptor.getAllValues();
        assertEquals(3, capturedBuyPoints.size(), "Three BuyPoints should have been saved.");


        BuyPoint parentBuyPoint = capturedBuyPoints.get(0);  // Assuming the first one is the parent
        assertEquals(new BigDecimal("10"), parentBuyPoint.getBuyAmount(), "Parent BuyPoint buy amount should be 10.");
        assertEquals(new BigDecimal("100"), parentBuyPoint.getBuyPrice(), "Parent BuyPoint buy price should be 100.");
        assertTrue(parentBuyPoint.getRepeatOnSell(), "Parent BuyPoint should repeat on sell.");
        assertEquals(1, parentBuyPoint.getSellPoints().size(), "Parent BuyPoint should have 1 associated SellPoint.");

        BuyPoint firstBuyPoint = capturedBuyPoints.get(1);
        assertEquals(new BigDecimal("1"), firstBuyPoint.getBuyAmount(), "First BuyPoint buy amount should be 1.");
        assertEquals(new BigDecimal("99"), firstBuyPoint.getBuyPrice(), "First BuyPoint buy price should be 99.");
        assertEquals(2, firstBuyPoint.getSellPoints().size(), "First BuyPoint should have 2 associated SellPoints.");

        BuyPoint secondBuyPoint = capturedBuyPoints.get(2);
        assertEquals(new BigDecimal("1"), secondBuyPoint.getBuyAmount(), "Second BuyPoint buy amount should be 1.");
        assertEquals(new BigDecimal("98"), secondBuyPoint.getBuyPrice(), "Second BuyPoint buy price should be 98.");
        assertEquals(2, secondBuyPoint.getSellPoints().size(), "Second BuyPoint should have 2 associated SellPoints.");

        SellPoint[] firstBuyPointSellPoints = firstBuyPoint.getSellPoints().toArray(new SellPoint[0]);
        SellPoint firstSellPoint11 = firstBuyPointSellPoints[0];  // Assuming this matches sellPoint11
        SellPoint firstSellPoint12 = firstBuyPointSellPoints[1];  // Assuming this matches sellPoint12
        assertEquals(new BigDecimal("0.5"), firstSellPoint11.getSellAmount(), "Sell amount for first sellPoint11 should be 0.5.");
        assertEquals(new BigDecimal("105"), firstSellPoint11.getSellPrice(), "Sell price for first sellPoint11 should be 105.");
        assertEquals(new BigDecimal("5"), firstSellPoint11.getProfitPercent(), "Profit percent for first sellPoint11 should be 5.");
        assertTrue(firstSellPoint11.getTakeHighestNumber(), "TakeHighestNumber for first sellPoint11 should be true.");

        assertEquals(new BigDecimal("0.5"), firstSellPoint12.getSellAmount(), "Sell amount for first sellPoint12 should be 0.5.");
        assertEquals(new BigDecimal("107"), firstSellPoint12.getSellPrice(), "Sell price for first sellPoint12 should be 107.");
        assertEquals(new BigDecimal("7"), firstSellPoint12.getProfitPercent(), "Profit percent for first sellPoint12 should be 7.");
        assertFalse(firstSellPoint12.getTakeHighestNumber(), "TakeHighestNumber for first sellPoint12 should be false.");

        SellPoint[] secondBuyPointSellPoints = secondBuyPoint.getSellPoints().toArray(new SellPoint[0]);
        SellPoint secondSellPoint21 = secondBuyPointSellPoints[0];  // Assuming this matches sellPoint21
        SellPoint secondSellPoint22 = secondBuyPointSellPoints[1];  // Assuming this matches sellPoint22
        assertEquals(new BigDecimal("0.5"), secondSellPoint21.getSellAmount(), "Sell amount for second sellPoint21 should be 0.5.");
        assertEquals(new BigDecimal("105"), secondSellPoint21.getSellPrice(), "Sell price for second sellPoint21 should be 105.");
        assertEquals(new BigDecimal("5"), secondSellPoint21.getProfitPercent(), "Profit percent for second sellPoint21 should be 5.");
        assertFalse(secondSellPoint21.getTakeHighestNumber(), "TakeHighestNumber for second sellPoint21 should be false.");

        assertEquals(new BigDecimal("0.5"), secondSellPoint22.getSellAmount(), "Sell amount for second sellPoint22 should be 0.5.");
        assertEquals(new BigDecimal("107"), secondSellPoint22.getSellPrice(), "Sell price for second sellPoint22 should be 107.");
        assertEquals(new BigDecimal("7"), secondSellPoint22.getProfitPercent(), "Profit percent for second sellPoint22 should be 7.");
        assertTrue(secondSellPoint22.getTakeHighestNumber(), "TakeHighestNumber for second sellPoint22 should be true.");
    }

    @Test
    void buyPointHasBeenHitWithSufficientFunds() {
        //If
        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyAmount(new BigDecimal("10"));
        buyPoint.setBuyPrice(new BigDecimal("100"));
        buyPoint.setActive(true);

        Market market = new Market();
        User user = new User();
        user.setAvailableBalance(new BigDecimal("1000"));
        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);

        buyPoint.setUserMarket(userMarket);

        //When
        buyPointService.buyPointHasBeenHit(buyPoint);

        //Then
        verify(orderService).makeBuyOrder(any(BuyPoint.class));
    }

    @Test
    void buyPointHasBeenHitWithUnsufficientFunds() {
        //If
        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyAmount(new BigDecimal("10"));
        buyPoint.setBuyPrice(new BigDecimal("100"));
        buyPoint.setActive(true);

        Market market = new Market();
        User user = new User();
        user.setAvailableBalance(new BigDecimal("500"));
        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);

        buyPoint.setUserMarket(userMarket);

        //When
        buyPointService.buyPointHasBeenHit(buyPoint);

        //Then
        verify(orderService, never()).makeBuyOrder(any(BuyPoint.class));
    }


}
