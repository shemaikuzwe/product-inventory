package com.example.user_service.interfaces;

import com.example.user_service.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public  interface  AccountRepository extends JpaRepository<Account, UUID> {
  Optional<Account> findAccountByAccountId(String accountId);
}
