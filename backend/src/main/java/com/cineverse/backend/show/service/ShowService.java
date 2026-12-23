
package com.cineverse.backend.show.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.movie.repository.MovieVersionRepository;
import com.cineverse.backend.show.entity.Show;
import com.cineverse.backend.show.repository.ShowRepository;
import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.LayoutRepository;
import com.cineverse.backend.theatre.repository.ScreenRepository;
import com.cineverse.backend.theatre.repository.TheatreRepository;
import com.cineverse.backend.show.entity.ShowPrice;
import com.cineverse.backend.show.repository.ShowPriceRepository;
import com.cineverse.backend.theatre.entity.TheatreDefaultPrice;
import com.cineverse.backend.theatre.repository.TheatreDefaultPriceRepository;
import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.repository.LayoutSeatRepository;
import com.cineverse.backend.show.entity.ShowSeat;
import com.cineverse.backend.show.repository.ShowSeatRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ShowService {

        private final ShowRepository showRepository;
        private final MovieVersionRepository movieVersionRepository;
        private final ScreenRepository screenRepository;
        private final LayoutRepository layoutRepository;
        private final TheatreRepository theatreRepository;
        private final TenantAuthorizationService tenantAuthorizationService;
        private final ShowPriceRepository showPriceRepository;
        private final TheatreDefaultPriceRepository theatreDefaultPriceRepository;
        private final LayoutSeatRepository layoutSeatRepository;
        private final ShowSeatRepository showSeatRepository;

        public ShowService(
                        ShowRepository showRepository,
                        MovieVersionRepository movieVersionRepository,
                        ScreenRepository screenRepository,
                        LayoutRepository layoutRepository,
                        TheatreRepository theatreRepository,
                        TenantAuthorizationService tenantAuthorizationService,
                        ShowPriceRepository showPriceRepository,
                        TheatreDefaultPriceRepository theatreDefaultPriceRepository,
                        LayoutSeatRepository layoutSeatRepository,
                        ShowSeatRepository showSeatRepository) {

                this.showRepository = showRepository;
                this.movieVersionRepository = movieVersionRepository;
                this.screenRepository = screenRepository;
                this.layoutRepository = layoutRepository;
                this.theatreRepository = theatreRepository;
                this.tenantAuthorizationService = tenantAuthorizationService;
                this.showPriceRepository = showPriceRepository;
                this.theatreDefaultPriceRepository = theatreDefaultPriceRepository;
                this.layoutSeatRepository = layoutSeatRepository;
                this.showSeatRepository = showSeatRepository;
        }

        @Transactional
        public Show createShow(
                        UUID userId,
                        UUID movieVersionId,
                        UUID screenId,
                        UUID layoutId,
                        Instant startAt,
                        Instant endAt) {

                if (startAt == null || endAt == null || !endAt.isAfter(startAt)) {
                        throw new IllegalArgumentException(
                                        "Show end time must be after start time");
                }

                if (!movieVersionRepository.existsById(movieVersionId)) {
                        throw new IllegalArgumentException(
                                        "Movie version not found");
                }

                Screen screen = screenRepository.findById(screenId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Screen not found"));

                if (!"ACTIVE".equals(screen.getStatus())) {
                        throw new IllegalArgumentException(
                                        "Screen is not active");
                }

                Layout layout = layoutRepository
                                .findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Layout does not belong to this screen"));

                if (!Boolean.TRUE.equals(layout.getIsActive())) {
                        throw new IllegalArgumentException(
                                        "Selected layout is not active");
                }

                Theatre theatre = theatreRepository
                                .findByTheatreId(screen.getTheatreId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Theatre not found"));

                if (!tenantAuthorizationService.canAccessChain(
                                userId, theatre.getChainId())) {
                        throw new SecurityException(
                                        "You are not authorized to manage shows for this theatre");
                }

                boolean overlappingShow = showRepository
                                .existsByScreenIdAndStartAtLessThanAndEndAtGreaterThanAndStatusNot(
                                                screenId,
                                                endAt,
                                                startAt,
                                                "CANCELLED");

                if (overlappingShow) {
                        throw new IllegalArgumentException(
                                        "Another show is already scheduled during this time");
                }

                Show show = new Show(
                                movieVersionId,
                                screenId,
                                layoutId,
                                startAt,
                                endAt);

                Show savedShow = showRepository.save(show);

                // Generate show-specific seat inventory from the selected layout
                List<LayoutSeat> layoutSeats = layoutSeatRepository.findAllByLayoutId(layoutId);

                if (layoutSeats.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Cannot create show because the selected layout has no seats");
                }

                List<ShowSeat> showSeats = layoutSeats.stream()
                                .map(layoutSeat -> new ShowSeat(
                                                savedShow.getShowId(),
                                                layoutSeat.getSeatId(),
                                                screenId,
                                                layoutId))
                                .toList();

                showSeatRepository.saveAll(showSeats);

                // Fetch theatre default prices
                List<TheatreDefaultPrice> defaultPrices = theatreDefaultPriceRepository.findAllByTheatreId(
                                theatre.getTheatreId());

                if (defaultPrices.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Cannot create show because this theatre has no default prices configured");
                }

                // Copy theatre default prices to the new show
                List<ShowPrice> showPrices = defaultPrices.stream()
                                .map(defaultPrice -> new ShowPrice(
                                                savedShow.getShowId(),
                                                defaultPrice.getSeatCategory(),
                                                defaultPrice.getPrice(),
                                                defaultPrice.getCurrency()))
                                .toList();

                showPriceRepository.saveAll(showPrices);

                return savedShow;
        }

        @Transactional(readOnly = true)
        public Show getShowById(UUID userId, UUID showId) {

                Show show = showRepository.findById(showId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Show not found"));

                validateShowAccess(userId, show.getScreenId());

                return show;
        }

        @Transactional(readOnly = true)
        public List<Show> getShowsByScreen(UUID userId, UUID screenId) {

                validateShowAccess(userId, screenId);

                return showRepository.findAllByScreenId(screenId);
        }

        private void validateShowAccess(UUID userId, UUID screenId) {

                Screen screen = screenRepository.findById(screenId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Screen not found"));

                Theatre theatre = theatreRepository
                                .findByTheatreId(screen.getTheatreId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Theatre not found"));

                if (!tenantAuthorizationService.canAccessChain(
                                userId, theatre.getChainId())) {

                        throw new SecurityException(
                                        "You are not authorized to access shows for this theatre");
                }
        }

}
