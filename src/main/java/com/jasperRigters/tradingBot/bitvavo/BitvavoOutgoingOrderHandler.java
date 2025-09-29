package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoOutgoingOrderDTO;
import com.jasperRigters.tradingBot.order.Order;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class BitvavoOutgoingOrderHandler {
    private static final Log logger = LogFactory.getLog(BitvavoOutgoingOrderHandler.class);
    private final BitvavoService bitvavoService;

    @Value("${bitvavo.api.url}")
    private String bitvavoApiUrl;
    private final RestTemplate restTemplate;

    public BitvavoOutgoingOrderHandler(RestTemplate restTemplate, BitvavoService bitvavoService) {
        this.restTemplate = restTemplate;
        this.bitvavoService = bitvavoService;
    }
    public void makeBitvavoOrder(Order order) {
        sendOutgoingBitavoOrder(createOutgoingBitvavoOrder(order));
    }

    public BitvavoOutgoingOrderDTO createOutgoingBitvavoOrder(Order order) {
        BitvavoOutgoingOrderDTO bitvavoOutgoingOrderDTO = new BitvavoOutgoingOrderDTO();

        bitvavoOutgoingOrderDTO.setMarket(bitvavoService.getMarketPair(order.getMarket()));
        bitvavoOutgoingOrderDTO.setSide(order.getSide());
        bitvavoOutgoingOrderDTO.setAmount(order.getAmount().toString());
        bitvavoOutgoingOrderDTO.setPrice(order.getPrice().toString());
        bitvavoOutgoingOrderDTO.setClientOrderId(order.getClientOrderId());

        return bitvavoOutgoingOrderDTO;
    }

    public void sendOutgoingBitavoOrder(BitvavoOutgoingOrderDTO bitvavoOutgoingOrderDTO) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<BitvavoOutgoingOrderDTO> request = new HttpEntity<>(bitvavoOutgoingOrderDTO, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(bitvavoApiUrl, request, String.class);

            logger.info("Response: " + response.getBody());
        } catch (RestClientException e) {
            logger.error("Error sending Bitvavo order: ", e);
            // Consider retry logic or alternative error handling here TODO
        }
    }
}
