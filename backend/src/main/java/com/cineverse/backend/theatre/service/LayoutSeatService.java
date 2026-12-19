
package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.entity.Seat;

import com.cineverse.backend.theatre.repository.LayoutRepository;
import com.cineverse.backend.theatre.repository.LayoutSeatRepository;
import com.cineverse.backend.theatre.repository.ScreenRepository;
import com.cineverse.backend.theatre.repository.SeatRepository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.cineverse.backend.theatre.dto.LayoutSeatResponse;
import com.cineverse.backend.theatre.entity.SeatCategory;

import java.util.HashMap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class LayoutSeatService {

        private final LayoutSeatRepository layoutSeatRepository;
        private final LayoutRepository layoutRepository;
        private final SeatRepository seatRepository;
        private final ScreenRepository screenRepository;
        private final TenantAuthorizationService tenantAuthorizationService;
        private final ObjectMapper objectMapper;

        public LayoutSeatService(
                        LayoutSeatRepository layoutSeatRepository,
                        LayoutRepository layoutRepository,
                        SeatRepository seatRepository,
                        ScreenRepository screenRepository,
                        TenantAuthorizationService tenantAuthorizationService,
                        ObjectMapper objectMapper) {

                this.layoutSeatRepository = layoutSeatRepository;
                this.layoutRepository = layoutRepository;
                this.seatRepository = seatRepository;
                this.screenRepository = screenRepository;
                this.tenantAuthorizationService = tenantAuthorizationService;
                this.objectMapper = objectMapper;
        }

        public List<LayoutSeatResponse> toLayoutSeatResponses(
                        List<LayoutSeat> layoutSeats) {

                if (layoutSeats == null || layoutSeats.isEmpty()) {
                        return new ArrayList<>();
                }

                UUID screenId = layoutSeats.get(0).getScreenId();

                Set<UUID> seatIds = layoutSeats.stream()
                                .map(LayoutSeat::getSeatId)
                                .collect(Collectors.toSet());

                List<Seat> seats = seatRepository
                                .findAllByScreenIdAndSeatIdIn(screenId, seatIds);

                Map<UUID, SeatCategory> categoryMap = new HashMap<>();

                for (Seat seat : seats) {
                        categoryMap.put(seat.getSeatId(), seat.getCategory());
                }

                return layoutSeats.stream()
                                .map(layoutSeat -> new LayoutSeatResponse(
                                                layoutSeat,
                                                categoryMap.get(layoutSeat.getSeatId())))
                                .collect(Collectors.toList());
        }

        public LayoutSeatResponse toLayoutSeatResponse(LayoutSeat layoutSeat) {

                List<LayoutSeatResponse> responses = toLayoutSeatResponses(List.of(layoutSeat));

                return responses.get(0);
        }

        private void verifyScreenAccess(UUID userId, UUID screenId) {

                Screen screen = screenRepository.findById(screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Screen not found"));

                if (!tenantAuthorizationService.canAccessChain(
                                userId, screen.getChainId())) {

                        throw new AccessDeniedException(
                                        "You are not authorized to manage this screen.");
                }
        }

        public List<LayoutSeat> getSeatsByLayout(
                        UUID userId,
                        UUID screenId,
                        UUID layoutId) {

                verifyScreenAccess(userId, screenId);

                layoutRepository.findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Layout not found for this screen"));

                return layoutSeatRepository
                                .findAllByLayoutIdOrderByRowLabelAscSeatNumberAsc(layoutId);
        }

        public List<LayoutSeat> getSeatsByRow(
                        UUID userId,
                        UUID screenId,
                        UUID layoutId,
                        String rowLabel) {

                verifyScreenAccess(userId, screenId);

                layoutRepository.findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Layout not found for this screen"));

                return layoutSeatRepository
                                .findAllByLayoutIdAndRowLabelOrderBySeatNumberAsc(
                                                layoutId,
                                                rowLabel);
        }

        @Transactional
        public List<LayoutSeat> addAllSeatsToLayout(
                        UUID userId,
                        UUID screenId,
                        UUID layoutId) {

                verifyScreenAccess(userId, screenId);

                Layout layout = layoutRepository
                                .findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Layout not found for this screen"));

                LayoutSpacing spacing = parseLayoutSpacing(layout.getLayoutConfig());

                List<Seat> activeSeats = seatRepository.findAllByScreenIdAndIsActiveTrue(screenId);

                if (activeSeats.isEmpty()) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "No active seats found for this screen");
                }

                List<LayoutSeat> existingPlacements = layoutSeatRepository.findAllByLayoutId(layoutId);

                Set<UUID> assignedSeatIds = existingPlacements.stream()
                                .map(LayoutSeat::getSeatId)
                                .collect(Collectors.toSet());

                Set<String> existingPositions = existingPlacements.stream()
                                .map(seat -> seat.getRowLabel() + "-" + seat.getSeatNumber())
                                .collect(Collectors.toSet());

                Pattern seatPattern = Pattern.compile("^([A-Z]+)([0-9]+)$");

                List<Seat> sortedSeats = activeSeats.stream()
                                .sorted(Comparator.comparing(Seat::getSeatCode))
                                .collect(Collectors.toList());

                List<LayoutSeat> newPlacements = new ArrayList<>();

                for (Seat seat : sortedSeats) {

                        if (assignedSeatIds.contains(seat.getSeatId())) {
                                continue;
                        }

                        Matcher matcher = seatPattern.matcher(
                                        seat.getSeatCode().toUpperCase());

                        if (!matcher.matches()) {
                                throw new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Invalid seat code: " + seat.getSeatCode());
                        }

                        String rowLabel = matcher.group(1);
                        int seatNumber = Integer.parseInt(matcher.group(2));

                        String positionKey = rowLabel + "-" + seatNumber;

                        if (!existingPositions.add(positionKey)) {
                                throw new ResponseStatusException(
                                                HttpStatus.CONFLICT,
                                                "Duplicate seat position: " + positionKey);
                        }

                        if (spacing.columns() != null
                                        && seatNumber > spacing.columns()) {
                                throw new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Seat number " + seatNumber
                                                                + " exceeds configured column count "
                                                                + spacing.columns());
                        }

                        int rowIndex = getRowIndex(rowLabel);

                        long aisleCount = spacing.aislesAfterColumns().stream()
                                        .filter(column -> column < seatNumber)
                                        .count();

                        BigDecimal positionX = BigDecimal.valueOf(seatNumber - 1L)
                                        .multiply(spacing.seatSpacingX())
                                        .add(BigDecimal.valueOf(aisleCount)
                                                        .multiply(spacing.aisleGap()));

                        BigDecimal positionY = BigDecimal.valueOf(rowIndex)
                                        .multiply(spacing.rowSpacingY());

                        LayoutSeat placement = new LayoutSeat(
                                        layout.getLayoutId(),
                                        screenId,
                                        seat.getSeatId(),
                                        rowLabel,
                                        seatNumber,
                                        positionX,
                                        positionY,
                                        BigDecimal.ZERO,
                                        "STANDARD");

                        newPlacements.add(placement);
                }

                if (newPlacements.isEmpty()) {
                        return existingPlacements;
                }

                List<LayoutSeat> savedPlacements = layoutSeatRepository.saveAll(newPlacements);

                List<LayoutSeat> result = new ArrayList<>(existingPlacements);
                result.addAll(savedPlacements);

                return result;
        }

        private LayoutSpacing parseLayoutSpacing(String layoutConfig) {

                try {
                        JsonNode config = objectMapper.readTree(
                                        layoutConfig == null || layoutConfig.isBlank()
                                                        ? "{}"
                                                        : layoutConfig);

                        if (config == null || !config.isObject()) {
                                throw new IllegalArgumentException(
                                                "Layout configuration must be a JSON object");
                        }

                        BigDecimal seatSpacingX = getPositiveDecimal(
                                        config, "seatSpacingX", "1.5");

                        BigDecimal rowSpacingY = getPositiveDecimal(
                                        config, "rowSpacingY", "1.5");

                        Integer columns = null;

                        if (config.has("columns") && !config.get("columns").isNull()) {

                                JsonNode columnsNode = config.get("columns");

                                if (!columnsNode.isIntegralNumber()
                                                || !columnsNode.canConvertToInt()
                                                || columnsNode.intValue() <= 0) {
                                        throw new IllegalArgumentException(
                                                        "columns must be a positive integer");
                                }

                                columns = columnsNode.intValue();
                        }

                        Set<Integer> aislesAfterColumns = new HashSet<>();

                        if (config.has("aislesAfterColumns")
                                        && !config.get("aislesAfterColumns").isNull()) {

                                JsonNode aislesNode = config.get("aislesAfterColumns");

                                if (!aislesNode.isArray()) {
                                        throw new IllegalArgumentException(
                                                        "aislesAfterColumns must be an array");
                                }

                                for (JsonNode aisleNode : aislesNode) {

                                        if (!aisleNode.isIntegralNumber()
                                                        || !aisleNode.canConvertToInt()) {
                                                throw new IllegalArgumentException(
                                                                "Aisle positions must be integers");
                                        }

                                        int aisleColumn = aisleNode.intValue();

                                        if (aisleColumn <= 0) {
                                                throw new IllegalArgumentException(
                                                                "Aisle positions must be positive");
                                        }

                                        if (columns != null && aisleColumn >= columns) {
                                                throw new IllegalArgumentException(
                                                                "An aisle must be placed before the last column");
                                        }

                                        if (!aislesAfterColumns.add(aisleColumn)) {
                                                throw new IllegalArgumentException(
                                                                "Duplicate aisle position: " + aisleColumn);
                                        }
                                }
                        }

                        BigDecimal aisleGap = getNonNegativeDecimal(
                                        config, "aisleGap", "0");

                        if (!aislesAfterColumns.isEmpty()
                                        && aisleGap.compareTo(BigDecimal.ZERO) <= 0) {
                                throw new IllegalArgumentException(
                                                "aisleGap must be greater than zero when aisles are configured");
                        }

                        return new LayoutSpacing(
                                        seatSpacingX,
                                        rowSpacingY,
                                        aisleGap,
                                        aislesAfterColumns,
                                        columns);

                } catch (JsonProcessingException | IllegalArgumentException exception) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid layout configuration: " + exception.getMessage());
                }
        }

        private BigDecimal getPositiveDecimal(
                        JsonNode config,
                        String fieldName,
                        String defaultValue) {

                BigDecimal value = getDecimal(config, fieldName, defaultValue);

                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                        fieldName + " must be greater than zero");
                }

                return value;
        }

        private BigDecimal getNonNegativeDecimal(
                        JsonNode config,
                        String fieldName,
                        String defaultValue) {

                BigDecimal value = getDecimal(config, fieldName, defaultValue);

                if (value.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalArgumentException(
                                        fieldName + " cannot be negative");
                }

                return value;
        }

        private BigDecimal getDecimal(
                        JsonNode config,
                        String fieldName,
                        String defaultValue) {

                JsonNode valueNode = config.get(fieldName);

                if (valueNode == null || valueNode.isNull()) {
                        return new BigDecimal(defaultValue);
                }

                if (!valueNode.isNumber()) {
                        throw new IllegalArgumentException(
                                        fieldName + " must be a number");
                }

                return valueNode.decimalValue();
        }

        @Transactional
        public LayoutSeat addSeatToLayout(
                        UUID userId,
                        UUID screenId,
                        UUID layoutId,
                        UUID seatId,
                        String rowLabel,
                        Integer seatNumber,
                        BigDecimal positionX,
                        BigDecimal positionY,
                        BigDecimal rotation,
                        String seatType) {

                verifyScreenAccess(userId, screenId);

                Layout layout = layoutRepository
                                .findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Layout not found for this screen"));

                Seat seat = seatRepository
                                .findBySeatIdAndScreenId(seatId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Seat not found in this screen"));

                if (!Boolean.TRUE.equals(seat.getIsActive())) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Cannot add an inactive seat to a layout");
                }

                if (layoutSeatRepository.existsByLayoutIdAndRowLabelAndSeatNumber(
                                layoutId, rowLabel, seatNumber)) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Seat number already exists in this row");
                }

                if (layoutSeatRepository.findByLayoutIdAndSeatId(
                                layoutId, seatId).isPresent()) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Seat is already assigned to this layout");
                }

                LayoutSeat layoutSeat = new LayoutSeat(
                                layout.getLayoutId(),
                                screenId,
                                seat.getSeatId(),
                                rowLabel,
                                seatNumber,
                                positionX,
                                positionY,
                                rotation,
                                seatType);

                return layoutSeatRepository.save(layoutSeat);
        }

        @Transactional
        public void removeSeatFromLayout(
                        UUID userId,
                        UUID screenId,
                        UUID layoutId,
                        UUID seatId) {

                verifyScreenAccess(userId, screenId);

                layoutRepository.findByLayoutIdAndScreenId(layoutId, screenId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Layout not found for this screen"));

                LayoutSeat layoutSeat = layoutSeatRepository
                                .findByLayoutIdAndSeatId(layoutId, seatId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Seat is not assigned to this layout"));

                layoutSeatRepository.delete(layoutSeat);
        }

        private int getRowIndex(String rowLabel) {

                int result = 0;

                for (int i = 0; i < rowLabel.length(); i++) {
                        result = result * 26
                                        + (rowLabel.charAt(i) - 'A' + 1);
                }

                return result - 1;
        }

        private record LayoutSpacing(
                        BigDecimal seatSpacingX,
                        BigDecimal rowSpacingY,
                        BigDecimal aisleGap,
                        Set<Integer> aislesAfterColumns,
                        Integer columns) {
        }
}
