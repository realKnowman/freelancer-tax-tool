package com.ftt.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Entity
@Data // This provides getYTunnus() automatically
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private String businessName;
    private String yTunnus; // The Finnish Business ID
    private String currency = "EUR";

    @ManyToOne
    private User user;
}