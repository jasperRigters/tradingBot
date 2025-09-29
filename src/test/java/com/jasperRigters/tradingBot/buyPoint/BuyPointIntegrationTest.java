package com.jasperRigters.tradingBot.buyPoint;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jasperRigters.tradingBot.bitvavo.BitvavoService;
import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;
import com.jasperRigters.tradingBot.market.*;
import com.jasperRigters.tradingBot.order.OrderService;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import com.jasperRigters.tradingBot.user.User;
import com.jasperRigters.tradingBot.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BuyPointIntegrationTest {
    @Autowired
    BitvavoService bitvavoService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Autowired
    private BuyPointService buyPointService;

    @Autowired
    private BuyPointRepository buyPointRepository;

    @Autowired
    private UserMarketService userMarketService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MarketRepository marketRepository;

    @Autowired
    private UserMarketRepository userMarketRepository;

    @Test
    @Transactional
    public void testBuyPointAndSellPointsPersistence() {
        //If
        Long userId = 1L;
        Long marketId = 1L;

        User user = new User();
        user.setId(userId);
        user = userRepository.save(user);

        Market market = new Market();
        market.setId(marketId);
        market = marketRepository.save(market);

        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);
        userMarket = userMarketRepository.save(userMarket);

        BigDecimal buyAmount = new BigDecimal("10");
        BigDecimal buyPrice = new BigDecimal("100");
        Boolean repeatOnSell = true;

        BuyPoint buyPoint1 = new BuyPoint();
        buyPoint1.setBuyAmount(new BigDecimal("1"));
        buyPoint1.setBuyPrice(new BigDecimal("99"));
        buyPoint1.setUserMarket(userMarket);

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

        BuyPoint buyPoint2 = new BuyPoint();
        buyPoint2.setBuyAmount(new BigDecimal("1"));
        buyPoint2.setBuyPrice(new BigDecimal("98"));
        buyPoint2.setUserMarket(userMarket);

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

        SellPoint sellPoint = new SellPoint();
        sellPoint.setSellAmount(new BigDecimal("10"));
        sellPoint.setSellPrice(new BigDecimal("105"));
        sellPoint.setProfitPercent(new BigDecimal("5"));
        sellPoint.setTakeHighestNumber(true);

        BuyPoint buyPoint = new BuyPoint();
        buyPoint.setBuyAmount(buyAmount);
        buyPoint.setBuyPrice(buyPrice);
        buyPoint.setRepeatOnSell(repeatOnSell);
        buyPoint.setSellPoints(Set.of(sellPoint));
        buyPoint.setUserMarket(userMarket);

        //When
        BuyPoint savedBuyPoint = buyPointRepository.save(buyPoint);

        buyPoint1.setParentBuyPoint(savedBuyPoint);
        buyPoint2.setParentBuyPoint(savedBuyPoint);

        BuyPoint savedBuyPoint1 = buyPointRepository.save(buyPoint1);
        BuyPoint savedBuyPoint2 = buyPointRepository.save(buyPoint2);

        // Flush and clear to ensure we are actually reading from the database in the next steps
        buyPointRepository.flush();

        //Then
        BuyPoint retrievedBuyPoint = buyPointRepository.findById(savedBuyPoint.getId()).orElseThrow();
        BuyPoint retrievedBuyPoint1 = buyPointRepository.findById(savedBuyPoint1.getId()).orElseThrow();
        BuyPoint retrievedBuyPoint2 = buyPointRepository.findById(savedBuyPoint2.getId()).orElseThrow();

        //Then
        assertNotNull(retrievedBuyPoint, "Retrieved BuyPoint should not be null");
        assertEquals(1, retrievedBuyPoint.getSellPoints().size(), "BuyPoint should have 1 associated SellPoints");

        assertNotNull(retrievedBuyPoint1, "Retrieved BuyPoint1 should not be null");
        assertEquals(2, retrievedBuyPoint1.getSellPoints().size(), "BuyPoint1 should have 2 associated SellPoints");

        assertNotNull(retrievedBuyPoint2, "Retrieved BuyPoint2 should not be null");
        assertEquals(2, retrievedBuyPoint2.getSellPoints().size(), "BuyPoint2 should have 2 associated SellPoints");

        assertEquals(retrievedBuyPoint, retrievedBuyPoint1.getParentBuyPoint(), "Parent BuyPoint of BuyPoint1 should be BuyPoint");
        assertEquals(retrievedBuyPoint, retrievedBuyPoint2.getParentBuyPoint(), "Parent BuyPoint of BuyPoint2 should be BuyPoint");

        assertEquals(userMarket.getId(), retrievedBuyPoint.getUserMarket().getId(), "UserMarket associated with BuyPoint should match");
        assertEquals(userMarket.getId(), retrievedBuyPoint1.getUserMarket().getId(), "UserMarket associated with BuyPoint1 should match");
        assertEquals(userMarket.getId(), retrievedBuyPoint2.getUserMarket().getId(), "UserMarket associated with BuyPoint2 should match");

        // Assertions for savedBuyPoint
        assertEquals(new BigDecimal("10"), retrievedBuyPoint.getBuyAmount(), "Buy amount for savedBuyPoint should be 10.");
        assertEquals(new BigDecimal("100"), retrievedBuyPoint.getBuyPrice(), "Buy price for savedBuyPoint should be 100.");
        assertEquals(Boolean.TRUE, retrievedBuyPoint.getRepeatOnSell(), "RepeatOnSell for savedBuyPoint should be true.");
        assertNull(retrievedBuyPoint.getParentBuyPoint(), "Parent BuyPoint for savedBuyPoint should be null.");
        assertEquals(userMarket.getId(), retrievedBuyPoint.getUserMarket().getId(), "UserMarket ID for savedBuyPoint should match.");

        // Assertions for savedBuyPoint1
        assertEquals(new BigDecimal("1"), retrievedBuyPoint1.getBuyAmount(), "Buy amount for savedBuyPoint1 should be 1.");
        assertEquals(new BigDecimal("99"), retrievedBuyPoint1.getBuyPrice(), "Buy price for savedBuyPoint1 should be 99.");
        assertNotNull(retrievedBuyPoint1.getParentBuyPoint(), "Parent BuyPoint for savedBuyPoint1 should not be null.");
        assertEquals(savedBuyPoint.getId(), retrievedBuyPoint1.getParentBuyPoint().getId(), "Parent BuyPoint ID for savedBuyPoint1 should match savedBuyPoint.");

        // Assertions for savedBuyPoint2
        assertEquals(new BigDecimal("1"), retrievedBuyPoint2.getBuyAmount(), "Buy amount for savedBuyPoint2 should be 1.");
        assertEquals(new BigDecimal("98"), retrievedBuyPoint2.getBuyPrice(), "Buy price for savedBuyPoint2 should be 98.");
        assertNotNull(retrievedBuyPoint2.getParentBuyPoint(), "Parent BuyPoint for savedBuyPoint2 should not be null.");
        assertEquals(savedBuyPoint.getId(), retrievedBuyPoint2.getParentBuyPoint().getId(), "Parent BuyPoint ID for savedBuyPoint2 should match savedBuyPoint.");

        // Fetching SellPoints from savedBuyPoint1 for assertions
        Set<SellPoint> sellPoints1 = retrievedBuyPoint1.getSellPoints();

        sellPoints1.forEach(retrievedSellPoint -> {
            if (retrievedSellPoint.getSellPrice().compareTo(new BigDecimal("105")) == 0) {
                assertEquals(new BigDecimal("0.5"), retrievedSellPoint.getSellAmount(), "Sell amount for sellPoint11 should be 0.5.");
                assertEquals(new BigDecimal("5"), retrievedSellPoint.getProfitPercent(), "Profit percent for sellPoint11 should be 5.");
                assertTrue(retrievedSellPoint.getTakeHighestNumber(), "TakeHighestNumber for sellPoint11 should be true.");
            } else if (retrievedSellPoint.getSellPrice().compareTo(new BigDecimal("107")) == 0) {
                assertEquals(new BigDecimal("0.5"), retrievedSellPoint.getSellAmount(), "Sell amount for sellPoint12 should be 0.5.");
                assertEquals(new BigDecimal("7"), retrievedSellPoint.getProfitPercent(), "Profit percent for sellPoint12 should be 7.");
                assertFalse(retrievedSellPoint.getTakeHighestNumber(), "TakeHighestNumber for sellPoint12 should be false.");
            }
        });

        // Fetching SellPoints from savedBuyPoint2 for assertions
        Set<SellPoint> sellPoints2 = retrievedBuyPoint2.getSellPoints();

        sellPoints2.forEach(retrievedSellPoint -> {
            if (retrievedSellPoint.getSellPrice().compareTo(new BigDecimal("105")) == 0) {
                assertEquals(new BigDecimal("0.5"), retrievedSellPoint.getSellAmount(), "Sell amount for sellPoint21 should be 0.5.");
                assertEquals(new BigDecimal("5"), retrievedSellPoint.getProfitPercent(), "Profit percent for sellPoint21 should be 5.");
                assertFalse(retrievedSellPoint.getTakeHighestNumber(), "TakeHighestNumber for sellPoint21 should be false.");
            } else if (retrievedSellPoint.getSellPrice().compareTo(new BigDecimal("107")) == 0) {
                assertEquals(new BigDecimal("0.5"), retrievedSellPoint.getSellAmount(), "Sell amount for sellPoint22 should be 0.5.");
                assertEquals(new BigDecimal("7"), retrievedSellPoint.getProfitPercent(), "Profit percent for sellPoint22 should be 7.");
                assertTrue(retrievedSellPoint.getTakeHighestNumber(), "TakeHighestNumber for sellPoint22 should be true.");
            }
        });
    }

    @Test
    @Transactional
    void buyPointControllerGetsHitWithDTO() throws Exception {
        //If
        Long userId = 1L;
        Long marketId = 1L;

        User user = new User();
        user.setId(userId);
        user = userRepository.save(user);

        Market market = new Market();
        market.setId(marketId);
        market.setSymbol("TEST");
        market = marketRepository.save(market);

        entityManager.flush();

        UserMarket userMarket = new UserMarket();
        userMarket.setUser(user);
        userMarket.setMarket(market);
        userMarket = userMarketRepository.save(userMarket);

        BuyPointDTO buyPointDTO = new BuyPointDTO();
        buyPointDTO.setUserId(1L);
        buyPointDTO.setMarketId(1L);
        buyPointDTO.setBuyPrice(new BigDecimal("100"));
        buyPointDTO.setBuyAmount(new BigDecimal("10"));
        buyPointDTO.setRepeatOnSell(true);

        BuyPointDTO buyPointDTOChild1 = new BuyPointDTO();
        buyPointDTOChild1.setBuyPrice(new BigDecimal("99"));
        buyPointDTOChild1.setBuyAmount(new BigDecimal("1"));
        buyPointDTOChild1.setRepeatOnSell(true);

        BuyPointDTO buyPointDTOChild2 = new BuyPointDTO();
        buyPointDTOChild2.setBuyPrice(new BigDecimal("98"));
        buyPointDTOChild2.setBuyAmount(new BigDecimal("1"));
        buyPointDTOChild2.setRepeatOnSell(true);

        SellPoint sellPoint = new SellPoint();
        sellPoint.setSellPrice(new BigDecimal("105"));
        sellPoint.setSellAmount(new BigDecimal("10"));
        sellPoint.setProfitPercent(new BigDecimal("5"));
        sellPoint.setTakeHighestNumber(true);

        SellPoint sellPointChild11 = new SellPoint();
        sellPointChild11.setSellPrice(new BigDecimal("105"));
        sellPointChild11.setSellAmount(new BigDecimal("0.5"));
        sellPointChild11.setProfitPercent(new BigDecimal("5"));
        sellPointChild11.setTakeHighestNumber(true);

        SellPoint sellPointChild12 = new SellPoint();
        sellPointChild12.setSellPrice(new BigDecimal("107"));
        sellPointChild12.setSellAmount(new BigDecimal("0.5"));
        sellPointChild12.setProfitPercent(new BigDecimal("7"));
        sellPointChild12.setTakeHighestNumber(false);

        SellPoint sellPointChild21 = new SellPoint();
        sellPointChild21.setSellPrice(new BigDecimal("105"));
        sellPointChild21.setSellAmount(new BigDecimal("0.5"));
        sellPointChild21.setProfitPercent(new BigDecimal("5"));
        sellPointChild21.setTakeHighestNumber(true);

        SellPoint sellPointChild22 = new SellPoint();
        sellPointChild22.setSellPrice(new BigDecimal("107"));
        sellPointChild22.setSellAmount(new BigDecimal("0.5"));
        sellPointChild22.setProfitPercent(new BigDecimal("7"));
        sellPointChild22.setTakeHighestNumber(false);

        buyPointDTO.setSellPoints(Set.of(sellPoint));
        buyPointDTOChild1.setSellPoints(Set.of(sellPointChild11, sellPointChild12));
        buyPointDTOChild2.setSellPoints(Set.of(sellPointChild21, sellPointChild22));

        buyPointDTO.setBuyPoints(Set.of(buyPointDTOChild1, buyPointDTOChild2));

        BitvavoTickDTO bitvavoTickDTO1 = new BitvavoTickDTO();
        bitvavoTickDTO1.setBestAsk("101");
        bitvavoTickDTO1.setMarket("TEST-EUR");

        BitvavoTickDTO bitvavoTickDTO2 = new BitvavoTickDTO();
        bitvavoTickDTO2.setBestAsk("100");
        bitvavoTickDTO2.setMarket("TEST-EUR");

        BitvavoTickDTO bitvavoTickDTO3 = new BitvavoTickDTO();
        bitvavoTickDTO3.setBestAsk("99");
        bitvavoTickDTO3.setMarket("TEST-EUR");

        BitvavoTickDTO bitvavoTickDTO4 = new BitvavoTickDTO();
        bitvavoTickDTO4.setBestAsk("98.5");
        bitvavoTickDTO4.setMarket("TEST-EUR");

        BitvavoTickDTO bitvavoTickDTO5 = new BitvavoTickDTO();
        bitvavoTickDTO5.setBestAsk("97.5");
        bitvavoTickDTO5.setMarket("TEST-EUR");

        String buyPointDTOJSON = objectMapper.writeValueAsString(buyPointDTO);
        String tickDTOJSON1 = objectMapper.writeValueAsString(bitvavoTickDTO1);
        String tickDTOJSON2 = objectMapper.writeValueAsString(bitvavoTickDTO2);
        String tickDTOJSON3 = objectMapper.writeValueAsString(bitvavoTickDTO3);
        String tickDTOJSON4 = objectMapper.writeValueAsString(bitvavoTickDTO4);
        String tickDTOJSON5 = objectMapper.writeValueAsString(bitvavoTickDTO5);

        //When
        mockMvc.perform(post("/buypoint")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buyPointDTOJSON))
                .andExpect(status().isOk());

        //Then
        List<BuyPoint> persistedBuyPoints = buyPointRepository.findAll();
        assertEquals(3, persistedBuyPoints.size(), "There should be 3 persisted BuyPoints");
        assertEquals(1, persistedBuyPoints.get(0).getSellPoints().size(), "The first BuyPoint should have 1 SellPoint");
        assertEquals(2, persistedBuyPoints.get(1).getSellPoints().size(), "The second BuyPoint should have 2 SellPoints");
        assertEquals(2, persistedBuyPoints.get(2).getSellPoints().size(), "The third BuyPoint should have 2 SellPoints");

        System.out.println(marketRepository.findBySymbol("TEST").getId());

//        //When
//        mockMvc.perform(post("/bitvavo/ticker")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(tickDTOJSON1))
//                .andExpect(status().isOk());
//        //Then
//        verify(orderService, times(0)).makeBuyOrder(any(BuyPoint.class));
//
//
//        //When
//        mockMvc.perform(post("/bitvavo/ticker")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(tickDTOJSON2))
//                .andExpect(status().isOk());
//        //Then
//        verify(orderService, times(1)).makeBuyOrder(any(BuyPoint.class));
//
//
//
//        //When
//        mockMvc.perform(post("/bitvavo/ticker")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(tickDTOJSON3))
//                .andExpect(status().isOk());
//        //Then
//        verify(orderService, times(1)).makeBuyOrder(any(BuyPoint.class));
//
//
//
//        //When
//        mockMvc.perform(post("/bitvavo/ticker")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(tickDTOJSON4))
//                .andExpect(status().isOk());
//        //Then
//        verify(orderService, times(0)).makeBuyOrder(any(BuyPoint.class));
//
//
//
//        //When
//        mockMvc.perform(post("/bitvavo/ticker")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(tickDTOJSON5))
//                .andExpect(status().isOk());
//        //Then
//        verify(orderService, times(1)).makeBuyOrder(any(BuyPoint.class));

    }
}

