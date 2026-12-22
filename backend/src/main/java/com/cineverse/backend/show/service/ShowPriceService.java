
package com.cineverse.backend.show.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.show.entity.Show;
import com.cineverse.backend.show.entity.ShowPrice;
import com.cineverse.backend.show.repository.ShowPriceRepository;
import com.cineverse.backend.show.repository.ShowRepository;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.ScreenRepository;
import com.cineverse.backend.theatre.repository.TheatreRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ShowPriceService {

    private static final Set<String> VALID_CATEGORIES = Set.of(
            "STANDARD",
            "PREMIUM",
            "RECLINER",
            "VIP",
            "ACCESSIBLE"
    );

    private final ShowPriceRepository showPriceRepository;
    private final ShowRepository showRepository;
    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public ShowPriceService(
            ShowPriceRepository showPriceRepository,
            ShowRepository showRepository,
            ScreenRepository screenRepository,
            TheatreRepository theatreRepository,
            TenantAuthorizationService tenantAuthorizationService) {

        this.showPriceRepository = showPriceRepository;
        this.showRepository = showRepository;
        this.screenRepository = screenRepository;
        this.theatreRepository = theatreRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    @Transactional
    public ShowPrice createPrice(
            UUID userId,
            UUID showId,
            String seatCategory,
            BigDecimal price,
            String currency) {

        validateShowAccess(userId, showId);
        validateCategory(seatCategory);

        if (showPriceRepository.existsByShowIdAndSeatCategory(
                showId, seatCategory)) {
            throw new IllegalArgumentException(
                    "Price already exists for this seat category");
        }

        ShowPrice showPrice = new ShowPrice(
                showId,
                seatCategory,
                price,
                currency
        );

        return showPriceRepository.save(showPrice);
    }

    @Transactional(readOnly = true)
    public List<ShowPrice> getPricesByShow(
            UUID userId,
            UUID showId) {

        validateShowAccess(userId, showId);

        return showPriceRepository.findAllByShowId(showId);
    }

    @Transactional
    public ShowPrice updatePrice(
            UUID userId,
            UUID showId,
            String seatCategory,
            BigDecimal price,
            String currency) {

        validateShowAccess(userId, showId);
        validateCategory(seatCategory);

        ShowPrice showPrice = showPriceRepository
                .findByShowIdAndSeatCategory(showId, seatCategory)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Price not found for this seat category"));

        showPrice.updatePrice(price);
        showPrice.updateCurrency(currency);

        return showPriceRepository.save(showPrice);
    }

    @Transactional
    public void deletePrice(
            UUID userId,
            UUID showId,
            String seatCategory) {

        validateShowAccess(userId, showId);
        validateCategory(seatCategory);

        ShowPrice showPrice = showPriceRepository
                .findByShowIdAndSeatCategory(showId, seatCategory)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Price not found for this seat category"));

        showPriceRepository.delete(showPrice);
    }

    private void validateCategory(String seatCategory) {

        if (seatCategory == null
                || !VALID_CATEGORIES.contains(seatCategory)) {
            throw new IllegalArgumentException(
                    "Invalid seat category. Supported categories: "
                            + VALID_CATEGORIES);
        }
    }

    private void validateShowAccess(UUID userId, UUID showId) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Show not found"));

        Screen screen = screenRepository.findById(show.getScreenId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Screen not found"));

        Theatre theatre = theatreRepository
                .findByTheatreId(screen.getTheatreId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Theatre not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, theatre.getChainId())) {

            throw new SecurityException(
                    "You are not authorized to manage prices for this show");
        }
    }
}
