package com.example.user_service.interfaces;


import com.example.user_service.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public  interface  UserRepository extends JpaRepository<User, UUID> {
    @EntityGraph(attributePaths = {"accounts"})
    Optional<User> findByEmail(String email);
}