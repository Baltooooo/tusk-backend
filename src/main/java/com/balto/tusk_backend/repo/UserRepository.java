package com.balto.tusk_backend.repo;

import com.balto.tusk_backend.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Integer> {
    Optional<UserModel> findByUsernameOrEmail(String username, String email);
    Optional<UserModel> findByEmail(String email);
    Optional<UserModel> findByUsername(String username);
}
