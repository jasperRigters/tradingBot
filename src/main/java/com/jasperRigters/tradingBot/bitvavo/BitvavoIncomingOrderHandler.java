package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoIncomingOrderDTO;
import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.buyPoint.BuyPointService;
import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.order.Order;
import com.jasperRigters.tradingBot.order.OrderRepository;
import com.jasperRigters.tradingBot.order.OrderService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class BitvavoIncomingOrderHandler {
    private final BitvavoService bitvavoService;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final BuyPointService buyPointService;

    public BitvavoIncomingOrderHandler(BitvavoService bitvavoService, OrderService orderService, OrderRepository orderRepository, BuyPointService buyPointService) {
        this.bitvavoService = bitvavoService;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.buyPointService = buyPointService;
    }

    public void handleIncomingBitvavoOrder(BitvavoIncomingOrderDTO bitvavoIncomingOrder) {
        Market market = bitvavoService.getMarketFromBitvavoMarket(bitvavoIncomingOrder.getMarket());
        Order order = orderRepository.findByMarketIdAndClientOrderId(
                        market.getId(),
                        bitvavoIncomingOrder.getClientOrderId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found for market: " + market.getName() + " and clientOrderId: " + bitvavoIncomingOrder.getClientOrderId())
                );

        order.setFee(new BigDecimal(bitvavoIncomingOrder.getFeePaid()));

        if(bitvavoIncomingOrder.getSide().equals("buy") && bitvavoIncomingOrder.getStatus().equals("filled")){
            orderService.buyOrderHasBeenFilled(order);
        }

        if(bitvavoIncomingOrder.getSide().equals("sell") && bitvavoIncomingOrder.getStatus().equals("filled")){
            BuyPoint buyPoint = order.getSellPoint().getBuyPoint();

            if(buyPoint.getRepeatOnSell() && order.getSellPoint().getParentSellPoint() == null) {
                buyPointService.activateBuyPoint(order.getSellPoint().getBuyPoint());
            }

            orderService.sellOrderHasBeenFilled(order);
        }
    }
}
