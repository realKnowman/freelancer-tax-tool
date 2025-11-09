package com.ftt.tax;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TaxEstimate(
        LocalDate from, LocalDate to,
        BigDecimal incomeNet,
        BigDecimal expenseNet,
        BigDecimal profitNet,
        BigDecimal vatCollected,
        BigDecimal vatPaid,
        BigDecimal vatDue,
        BigDecimal estIncomeTax
) {}
