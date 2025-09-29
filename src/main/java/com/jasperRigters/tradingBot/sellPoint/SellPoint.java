package com.jasperRigters.tradingBot.sellPoint;

import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.order.Order;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "sell_points")
public class SellPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sell_price", precision = 18, scale = 8)
    private BigDecimal sellPrice;

    @Column(name = "sell_amount", precision = 18, scale = 8)
    private BigDecimal sellAmount;

    @Column(name = "profit_percent", precision = 18, scale = 8)
    private BigDecimal profitPercent;

    @Column(name = "take_highest_number")
    private Boolean takeHighestNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buy_point_id")
    private BuyPoint buyPoint;

    @OneToMany(mappedBy = "sellPoint", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<Order> orders;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private BuyPoint parentSellPoint;

    public Long getId() {
        return id;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(BigDecimal sellPrice) {
        this.sellPrice = sellPrice;
    }

    public BigDecimal getSellAmount() {
        return sellAmount;
    }

    public void setSellAmount(BigDecimal sellAmount) {
        this.sellAmount = sellAmount;
    }

    public BigDecimal getProfitPercent() {
        return profitPercent;
    }

    public void setProfitPercent(BigDecimal profitPercent) {
        this.profitPercent = profitPercent;
    }

    public Boolean getTakeHighestNumber() {
        return takeHighestNumber;
    }

    public void setTakeHighestNumber(Boolean takeHighestNumber) {
        this.takeHighestNumber = takeHighestNumber;
    }

    public BuyPoint getBuyPoint() {
        return buyPoint;
    }

    public void setBuyPoint(BuyPoint buyPoint) {
        this.buyPoint = buyPoint;
    }

    public Set<Order> getOrders() {
        return orders;
    }

    public void setOrders(Set<Order> orders) {
        this.orders = orders;
    }

    public BuyPoint getParentSellPoint() {
        return parentSellPoint;
    }

    public void setParentSellPoint(BuyPoint parentSellPoint) {
        this.parentSellPoint = parentSellPoint;
    }
}