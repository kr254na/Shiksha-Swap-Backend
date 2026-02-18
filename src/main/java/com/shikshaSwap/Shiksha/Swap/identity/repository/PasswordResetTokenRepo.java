package com.shikshaSwap.Shiksha.Swap.identity.repository;

import com.shikshaSwap.Shiksha.Swap.identity.model.PasswordResetToken;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepo extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenAndUserEmail(String token, String email);
    void deleteByUser(User user); // To clear old tokens before sending a new one
}