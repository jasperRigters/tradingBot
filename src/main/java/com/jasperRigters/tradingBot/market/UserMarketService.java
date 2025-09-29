package com.jasperRigters.tradingBot.market;

import com.jasperRigters.tradingBot.user.User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserMarketService {

    private final UserMarketRepository userMarketRepository;

    public UserMarketService(UserMarketRepository userMarketRepository) {
        this.userMarketRepository = userMarketRepository;
    }

    public UserMarket findUserMarket(User user, Market market) {
        Optional<UserMarket> existingUserMarket = userMarketRepository.findUserMarketByMarketIdAndUserId(market.getId(), user.getId());

        if(existingUserMarket.isEmpty()) {
            UserMarket userMarket = new UserMarket();
            userMarket.setMarket(market);
            userMarket.setUser(user);
            return userMarketRepository.save(userMarket);
        }

        return existingUserMarket.get();
    }
}
