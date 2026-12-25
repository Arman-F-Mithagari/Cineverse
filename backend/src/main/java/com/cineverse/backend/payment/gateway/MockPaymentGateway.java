package com.cineverse.backend.payment.gateway;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@ConditionalOnProperty(
        name = "app.payment.gateway",
        havingValue = "mock"
)
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public String getGatewayName() {
        return "MOCK";
    }

    @Override
    public String createOrder(
            UUID paymentId,
            BigDecimal amount,
            String currency
    ) {
        return "MOCK_ORDER_" + paymentId;
    }
}

