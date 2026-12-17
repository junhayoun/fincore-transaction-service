package com.fincore.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(
        @NotBlank @Size(max=80) String orderId,
        @NotNull @DecimalMin("0.01") @Digits(integer=17, fraction=2) BigDecimal amount
) { }
