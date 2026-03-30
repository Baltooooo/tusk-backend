package com.balto.tusk_backend.repo;

import com.balto.tusk_backend.model.ResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResetTokenRepository extends JpaRepository<ResetToken, Integer> {
    Optional<ResetToken> findByToken(String token);
}
