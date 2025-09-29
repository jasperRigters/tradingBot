package com.jasperRigters.tradingBot.market;

import com.jasperRigters.tradingBot.market.UserMarket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserMarketRepository extends JpaRepository<UserMarket, Long> {
    Optional<UserMarket> findUserMarketByMarketIdAndUserId(Long marketId, Long userId);

}
