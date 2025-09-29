package com.jasperRigters.tradingBot.market;

import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.user.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "user_markets")
public class UserMarket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_buy_amount")
    private BigDecimal totalBuyAmount = BigDecimal.ZERO;

    @Column(name = "total_sell_amount")
    private BigDecimal totalSellAmount = BigDecimal.ZERO;

    @Column(name = "total_buy_price")
    private BigDecimal totalBuyPrice = BigDecimal.ZERO;

    @Column(name = "total_sell_price")
    private BigDecimal totalSellPrice = BigDecimal.ZERO;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "market_id", referencedColumnName = "id")
    private Market market;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "userMarket")
    private Set<BuyPoint> buyPoints;

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Market getMarket() {
        return market;
    }

    public void setMarket(Market market) {
        this.market = market;
    }

    public Set<BuyPoint> getBuyPoints() {
        return buyPoints;
    }

    public void setBuyPoints(Set<BuyPoint> buyPoints) {
        this.buyPoints = buyPoints;
    }

    public BigDecimal getTotalBuyAmount() {
        return totalBuyAmount;
    }

    public void setTotalBuyAmount(BigDecimal totalBuyAmount) {
        this.totalBuyAmount = totalBuyAmount;
    }

    public BigDecimal getTotalSellAmount() {
        return totalSellAmount;
    }

    public void setTotalSellAmount(BigDecimal totalSellAmount) {
        this.totalSellAmount = totalSellAmount;
    }

    public BigDecimal getTotalBuyPrice() {
        return totalBuyPrice;
    }

    public void setTotalBuyPrice(BigDecimal totalBuyPrice) {
        this.totalBuyPrice = totalBuyPrice;
    }

    public BigDecimal getTotalSellPrice() {
        return totalSellPrice;
    }

    public void setTotalSellPrice(BigDecimal totalSellPrice) {
        this.totalSellPrice = totalSellPrice;
    }
}