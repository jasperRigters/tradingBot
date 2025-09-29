package com.jasperRigters.tradingBot.buyPoint;

import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.order.Order;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "buy_points")
public class BuyPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "buy_price", precision = 18, scale = 8)
    private BigDecimal buyPrice;

    @Column(name = "buy_amount", precision = 18, scale = 8)
    private BigDecimal buyAmount;

    @Column(name = "repeat_on_sell")
    private Boolean repeatOnSell;

    @Column(name = "repeat_count")
    private Integer repeatCount;

    @Column(name = "active")
    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_market_id")
    private UserMarket userMarket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private BuyPoint parentBuyPoint;

    @OneToMany(mappedBy = "buyPoint", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<SellPoint> sellPoints;

    @OneToMany(mappedBy = "buyPoint", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<Order> orders;

    public Long getId() {
        return id;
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

    public Integer getRepeatCount() {
        return repeatCount;
    }

    public void setRepeatCount(Integer repeatCount) {
        this.repeatCount = repeatCount;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public UserMarket getUserMarket() {
        return userMarket;
    }

    public void setUserMarket(UserMarket userMarket) {
        this.userMarket = userMarket;
    }

    public BuyPoint getParentBuyPoint() {
        return parentBuyPoint;
    }

    public void setParentBuyPoint(BuyPoint parentBuyPoint) {
        this.parentBuyPoint = parentBuyPoint;
    }

    public Set<SellPoint> getSellPoints() {
        return sellPoints;
    }

    public void setSellPoints(Set<SellPoint> sellPoints) {
        this.sellPoints = sellPoints;
    }

    public Set<Order> getOrders() {
        return orders;
    }

    public void setOrders(Set<Order> orders) {
        this.orders = orders;
    }
}