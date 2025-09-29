package com.jasperRigters.tradingBot.market;

import com.jasperRigters.tradingBot.order.Order;
import jakarta.persistence.*;

import java.util.List;
import java.util.Set;

@Entity
@Table(name = "markets")
public class Market {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String symbol;

    private Integer decimals;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "market", cascade = CascadeType.ALL)
    private Set<UserMarket> userMarkets;

    @OneToMany(mappedBy = "market")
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

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getDecimals() {
        return decimals;
    }

    public void setDecimals(Integer decimals) {
        this.decimals = decimals;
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