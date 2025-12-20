package com.ftt.domain;

public class TaxConstants {
    // September 2024 -> 2025 standard rate
    public static final double VAT_STANDARD_RATE = 0.255;

    // New 2025 Threshold
    public static final double VAT_REGISTRATION_THRESHOLD = 20000.0;

    // Finnish MyTax (OmaVero) Field Codes
    public static final String OMAVERO_FIELD_SALES_VAT = "301";
    public static final String OMAVERO_FIELD_DEDUCTIBLE_VAT = "307";
    public static final String OMAVERO_FIELD_NET_PAYABLE = "308";
}