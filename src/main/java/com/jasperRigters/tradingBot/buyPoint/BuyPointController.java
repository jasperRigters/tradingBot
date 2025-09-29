package com.jasperRigters.tradingBot.buyPoint;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BuyPointController {

    private final BuyPointService buyPointService;

    public BuyPointController(BuyPointService buyPointService) {
        this.buyPointService = buyPointService;
    }

    @PostMapping("/buypoint")
    public void addBuyPoint(@RequestBody BuyPointDTO buyPointDTO) {
        buyPointService.createBuyPoint(buyPointDTO);
    }
}
