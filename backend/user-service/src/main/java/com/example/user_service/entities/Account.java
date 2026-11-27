package com.example.user_service.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    private String provider;

    private UUID userId;

    private String password;

    private  String accountId;

    public Account(String provider, String password, UUID userId,String accountId) {
        this.provider = provider;
        this.password = password;
        this.userId = userId;
        this.accountId=accountId;
    }

}

