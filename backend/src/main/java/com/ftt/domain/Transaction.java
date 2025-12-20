package com.ftt.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transaction")
@Getter
@Setter
@NoArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore  // 👈 Prevents ByteBuddy proxy serialization
    private Account account;

    @Column(nullable = false)  // INCOME or EXPENSE
    private String type;

    @Column(name = "tx_date", nullable = false)
    private LocalDate txDate;

    @Column(name = "amount_gross", precision = 12, scale = 2, nullable = false)
    private BigDecimal amountGross;

    @Column(name = "vat_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal vatRate = new BigDecimal("25.50");

    @Column(name = "amount_vat", precision = 12, scale = 2, nullable = false)
    private BigDecimal amountVat;

    @Column(name = "amount_net", precision = 12, scale = 2, nullable = false)
    private BigDecimal amountNet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonIgnore  // 👈 Also prevents proxy loop for Category
    private Category category;

    private String note;

    @Column(name = "attachment_url")
    private String attachmentUrl;

    // Optional: expose IDs for frontend use without fetching proxies
    @Transient
    private UUID accountId;

    @Transient
    private UUID categoryId;

    @PostLoad
    private void onLoad() {
        if (account != null) this.accountId = account.getId();
        if (category != null) this.categoryId = category.getId();
    }
}
