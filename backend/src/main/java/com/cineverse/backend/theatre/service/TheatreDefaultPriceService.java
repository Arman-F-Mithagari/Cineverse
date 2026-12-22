
package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.dto.CreateTheatreDefaultPriceRequest;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.entity.TheatreDefaultPrice;
import com.cineverse.backend.theatre.repository.TheatreDefaultPriceRepository;
import com.cineverse.backend.theatre.repository.TheatreRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class TheatreDefaultPriceService {

    private static final Set<String> VALID_CATEGORIES = Set.of(
            "STANDARD",
            "PREMIUM",
            "RECLINER",
            "VIP",
            "ACCESSIBLE"
    );

    private final TheatreDefaultPriceRepository priceRepository;
    private final TheatreRepository theatreRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public TheatreDefaultPriceService(
            TheatreDefaultPriceRepository priceRepository,
            TheatreRepository theatreRepository,
            TenantAuthorizationService tenantAuthorizationService) {

        this.priceRepository = priceRepository;
        this.theatreRepository = theatreRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    @Transactional
    public TheatreDefaultPrice createPrice(
            UUID userId,
            UUID theatreId,
            String seatCategory,
            CreateTheatreDefaultPriceRequest request) {

        validateTheatreAccess(userId, theatreId);
        validateCategory(seatCategory);

        if (priceRepository.existsByTheatreIdAndSeatCategory(
                theatreId, seatCategory)) {

            throw new IllegalArgumentException(
                    "Default price already exists for this seat category");
        }

        TheatreDefaultPrice price = new TheatreDefaultPrice(
                theatreId,
                seatCategory,
                request.getPrice(),
                request.getCurrency()
        );

        return priceRepository.save(price);
    }

    @Transactional(readOnly = true)
    public List<TheatreDefaultPrice> getPricesByTheatre(
            UUID userId,
            UUID theatreId) {

        validateTheatreAccess(userId, theatreId);

        return priceRepository.findAllByTheatreId(theatreId);
    }

    @Transactional
    public TheatreDefaultPrice updatePrice(
            UUID userId,
            UUID theatreId,
            String seatCategory,
            CreateTheatreDefaultPriceRequest request) {

        validateTheatreAccess(userId, theatreId);
        validateCategory(seatCategory);

        TheatreDefaultPrice price = priceRepository
                .findByTheatreIdAndSeatCategory(theatreId, seatCategory)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Default price not found for this seat category"));

        price.updatePrice(request.getPrice());
        price.updateCurrency(
                request.getCurrency() != null
                        ? request.getCurrency()
                        : "INR"
        );

        return priceRepository.save(price);
    }

    @Transactional
    public void deletePrice(
            UUID userId,
            UUID theatreId,
            String seatCategory) {

        validateTheatreAccess(userId, theatreId);
        validateCategory(seatCategory);

        TheatreDefaultPrice price = priceRepository
                .findByTheatreIdAndSeatCategory(theatreId, seatCategory)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Default price not found for this seat category"));

        priceRepository.delete(price);
    }

    private void validateCategory(String seatCategory) {

        if (seatCategory == null ||
                !VALID_CATEGORIES.contains(seatCategory)) {

            throw new IllegalArgumentException(
                    "Invalid seat category. Supported categories: "
                            + VALID_CATEGORIES);
        }
    }

    private void validateTheatreAccess(
            UUID userId,
            UUID theatreId) {

        Theatre theatre = theatreRepository
                .findByTheatreId(theatreId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Theatre not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, theatre.getChainId())) {

            throw new SecurityException(
                    "You are not authorized to manage pricing for this theatre");
        }
    }
}

