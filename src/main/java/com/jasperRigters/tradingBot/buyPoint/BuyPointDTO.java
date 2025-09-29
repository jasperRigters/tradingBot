package com.jasperRigters.tradingBot.buyPoint;

import com.jasperRigters.tradingBot.sellPoint.SellPoint;

import java.math.BigDecimal;
import java.util.Set;

public class BuyPointDTO {

    private Long userId;

    private Long marketId;

    private BigDecimal buyPrice;

    private BigDecimal buyAmount;

    private Boolean repeatOnSell;

    private Set<BuyPointDTO> buyPoints;

    private Set<SellPoint> sellPoints;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMarketId() {
        return marketId;
    }

    public void setMarketId(Long marketId) {
        this.marketId = marketId;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(BigDecimal buyPrice) {
        this.buyPrice = buyPrice;
    }

    public BigDecimal getBuyAmount() {
        return buyAmount;
    }

    public void setBuyAmount(BigDecimal buyAmount) {
        this.buyAmount = buyAmount;
    }

    public Boolean getRepeatOnSell() {
        return repeatOnSell;
    }

    public void setRepeatOnSell(Boolean repeatOnSell) {
        this.repeatOnSell = repeatOnSell;
    }

    public Set<BuyPointDTO> getBuyPoints() {
        return buyPoints;
    }

    public void setBuyPoints(Set<BuyPointDTO> buyPoints) {
        this.buyPoints = buyPoints;
    }

    public Set<SellPoint> getSellPoints() {
        return sellPoints;
    }

    public void setSellPoints(Set<SellPoint> sellPoints) {
        this.sellPoints = sellPoints;
    }
}
