package com.engineering.digest.rest_demo.repository;

import com.engineering.digest.rest_demo.model.RefreshToken;
import com.engineering.digest.rest_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Integer> {
    void deleteByUser(User user);
    Optional<RefreshToken> findByToken(String token);
}
