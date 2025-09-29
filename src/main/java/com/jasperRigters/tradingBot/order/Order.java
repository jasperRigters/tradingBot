package com.jasperRigters.tradingBot.order;

import com.jasperRigters.tradingBot.buyPoint.BuyPoint;
import com.jasperRigters.tradingBot.market.Market;
import com.jasperRigters.tradingBot.sellPoint.SellPoint;
import com.jasperRigters.tradingBot.user.User;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "clientorderid")
    private String clientOrderId;
    private String side;
    private BigDecimal amount;
    private BigDecimal price;
    private String currency;
    private Long created;
    private Long updated;
    private BigDecimal fee;
    private String status;

    @ManyToOne
    @JoinColumn(name = "market_id")
    private Market market;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buy_point_id")
    private BuyPoint buyPoint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sell_point_id")
    private SellPoint sellPoint;

    public Long getId() {
        return id;
    }

    public String getClientOrderId() {
        return clientOrderId;
    }

    public void setClientOrderId(String clientOrderId) {
        this.clientOrderId = clientOrderId;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Long getCreated() {
        return created;
    }

    public void setCreated(Long created) {
        this.created = created;
    }

    public Long getUpdated() {
        return updated;
    }

    public void setUpdated(Long updated) {
        this.updated = updated;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Market getMarket() {
        return market;
    }

    public void setMarket(Market market) {
        this.market = market;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }


    public BuyPoint getBuyPoint() {
        return buyPoint;
    }

    public void setBuyPoint(BuyPoint buyPoint) {
        this.buyPoint = buyPoint;
    }

    public SellPoint getSellPoint() {
        return sellPoint;
    }

    public void setSellPoint(SellPoint sellPoint) {
        this.sellPoint = sellPoint;
    }
}
