package com.jasperRigters.tradingBot.user;

import com.jasperRigters.tradingBot.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {


}
