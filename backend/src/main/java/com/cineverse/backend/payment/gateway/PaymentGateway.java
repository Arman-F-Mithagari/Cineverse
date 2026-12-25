package com.cineverse.backend.payment.gateway;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGateway {

    String getGatewayName();

    String createOrder(
            UUID paymentId,
            BigDecimal amount,
            String currency
    );
}
