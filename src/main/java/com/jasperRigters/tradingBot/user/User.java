package com.jasperRigters.tradingBot.user;

import com.jasperRigters.tradingBot.market.UserMarket;
import com.jasperRigters.tradingBot.order.Order;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "available_balance")
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(name = "fees_paid")
    private BigDecimal feesPaid = BigDecimal.ZERO;

    private String currency;

    private String following;

    @OneToMany(mappedBy = "user")
    private Set<UserMarket> userMarkets;

    @OneToMany(mappedBy = "user")
    private List<Order> orders;

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance;
    }

    public BigDecimal getFeesPaid() {
        return feesPaid;
    }

    public void setFeesPaid(BigDecimal feesPaid) {
        this.feesPaid = feesPaid;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getFollowing() {
        return following;
    }

    public void setFollowing(String following) {
        this.following = following;
    }

    public Set<UserMarket> getUserMarkets() {
        return userMarkets;
    }

    public void setUserMarkets(Set<UserMarket> userMarkets) {
        this.userMarkets = userMarkets;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }


}