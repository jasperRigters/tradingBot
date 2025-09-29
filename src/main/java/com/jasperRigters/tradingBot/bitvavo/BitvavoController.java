package com.jasperRigters.tradingBot.bitvavo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoIncomingOrderDTO;
import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BitvavoController {
    private static final Log logger = LogFactory.getLog(BitvavoController.class);
    private final BitvavoService bitvavoService;
    private final BitvavoTickQueHandler tickProcessor;
    private final ObjectMapper objectMapper;
    private final BitvavoIncomingOrderHandler bitvavoIncomingOrderHandler;


    public BitvavoController(BitvavoService bitvavoService, ObjectMapper objectMapper, BitvavoIncomingOrderHandler bitvavoIncomingOrderHandler, BitvavoTickerHandler bitvavoTickerHandler) {
        this.bitvavoService = bitvavoService;
        this.tickProcessor = new BitvavoTickQueHandler(bitvavoTickerHandler);
        this.objectMapper = objectMapper;
        this.bitvavoIncomingOrderHandler = bitvavoIncomingOrderHandler;
    }

    @PostMapping("/bitvavo/market")
    public ResponseEntity<?> handleMarket(@RequestBody JsonNode requestBody) {
        try {
            requestBody.forEach(bitvavoService::handleMarket);
        } catch (Exception e) {
        }
        return ResponseEntity.ok("Received market");

    }

    @GetMapping("/bitvavo/markets")
    public List<String> getAllMarketPairs() {
        return bitvavoService.getAllMarketPairs();
    }

    @PostMapping("/bitvavo/ticker")
    public void handleTicker(@RequestBody BitvavoTickDTO bitvavoTick) {
       // logger.info("Received Bitvavo tick: " + bitvavoTick.getMarket());
        tickProcessor.handleTick(bitvavoTick);
    }

    @PostMapping("/bitvavo/order")
    public ResponseEntity<?> handleOrder(@RequestBody JsonNode requestBody) {
        try {
            if (requestBody.has("errorCode")) {
                String errorMessage = requestBody.get("error").asText();
                int errorCode = requestBody.get("errorCode").asInt();
                logger.info(String.format("Error %d: %s", errorCode, errorMessage));
                return ResponseEntity.badRequest().body(String.format("Error %d: %s", errorCode, errorMessage));
            } else {
                BitvavoIncomingOrderDTO order = objectMapper.treeToValue(requestBody, BitvavoIncomingOrderDTO.class);
                logger.info("Received Bitvavo order: " +
                        "\norderType: " + order.getOrderType() +
                        "\nside: " + order.getSide() +
                        "\namount: " + order.getAmount() +
                        "\nonHold: " + order.getOnHold() +
                        "\norderId: " + order.getOrderId() +
                        "\ncreated: " + order.getCreated() +
                        "\nclientOrderId: " + order.getClientOrderId() +
                        "\nfilledAmount: " + order.getFilledAmount() +
                        "\nmarket: " + order.getMarket() +
                        "\nfilledAmountQuote: " + order.getFilledAmountQuote() +
                        "\nprice: " + order.getPrice() +
                        "\namountRemaining: " + order.getAmountRemaining() +
                        "\nfeePaid: " + order.getFeePaid() +
                        "\nonHoldCurrency: " + order.getOnHoldCurrency() +
                        "\nupdated: " + order.getUpdated() +
                        "\nstatus: " + order.getStatus());

                bitvavoIncomingOrderHandler.handleIncomingBitvavoOrder(order);
                return ResponseEntity.ok(order); // Or any other appropriate response
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid request format");
        }
    }
}
