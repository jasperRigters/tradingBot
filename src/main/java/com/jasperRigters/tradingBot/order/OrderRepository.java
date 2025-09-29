package com.jasperRigters.tradingBot.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{
    Optional<Order> findByMarketIdAndClientOrderId(Long id, String clientOrderId);
}