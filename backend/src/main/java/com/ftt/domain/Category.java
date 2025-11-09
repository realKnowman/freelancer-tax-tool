package com.ftt.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "category",
        uniqueConstraints = @UniqueConstraint(columnNames = {"account_id","type","name"})
)
@Getter @Setter @NoArgsConstructor
public class Category {
    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)  // INCOME or EXPENSE
    private String type;

    @Column(nullable = false)
    private String name;

    @Column(name = "vat_rate", precision = 5, scale = 2)
    private BigDecimal vatRate = new BigDecimal("24.00");

    @Column(name = "is_active")
    private Boolean isActive = true;
}
