package com.jasperRigters.tradingBot.buyPoint;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface BuyPointRepository extends JpaRepository<BuyPoint, Long> {
    Set<BuyPoint> findByParentBuyPointId(Long parentBuyPointId);
}
