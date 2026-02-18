package com.shikshaSwap.Shiksha.Swap.identity.repository;

import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {
    User findByUsername(String username);
    User findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Page<User> findByRole(Role role, Pageable pageable);
}
