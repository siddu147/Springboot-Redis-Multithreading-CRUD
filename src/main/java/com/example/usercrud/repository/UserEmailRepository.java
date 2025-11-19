package com.example.usercrud.repository;

import com.example.usercrud.entity.UserEmail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserEmailRepository extends JpaRepository<UserEmail, Long> {
    Optional<UserEmail> findByUserId(Long userId);
}
