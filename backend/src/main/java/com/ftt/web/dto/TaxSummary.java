package com.ftt.web.dto;

import java.math.BigDecimal;

public record TaxSummary(
        BigDecimal incomeNet, BigDecimal expenseNet,
        BigDecimal vatOnSales, BigDecimal vatOnExpenses,
        BigDecimal vatDue, BigDecimal profit,
        BigDecimal incomeTaxEstimate
) {}
