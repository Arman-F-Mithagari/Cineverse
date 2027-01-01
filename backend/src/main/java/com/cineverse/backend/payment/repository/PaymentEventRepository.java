
package com.cineverse.backend.payment.repository;

import com.cineverse.backend.payment.entity.PaymentEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.util.UUID;

public interface PaymentEventRepository
        extends JpaRepository<PaymentEvent, UUID> {

    Optional<PaymentEvent> findByGatewayAndGatewayEventId(
            String gateway,
            String gatewayEventId
    );

    boolean existsByGatewayAndGatewayEventId(
            String gateway,
            String gatewayEventId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM PaymentEvent e
            WHERE e.gateway = :gateway
              AND e.gatewayEventId = :gatewayEventId
            """)
    Optional<PaymentEvent> findByGatewayAndGatewayEventIdForUpdate(
            @Param("gateway") String gateway,
            @Param("gatewayEventId") String gatewayEventId
    );
}
