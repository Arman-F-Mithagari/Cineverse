package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.repository.LayoutRepository;
import com.cineverse.backend.theatre.repository.ScreenRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LayoutService {

    private final LayoutRepository layoutRepository;
    private final ScreenRepository screenRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public LayoutService(
            LayoutRepository layoutRepository,
            ScreenRepository screenRepository,
            TenantAuthorizationService tenantAuthorizationService
    ) {
        this.layoutRepository = layoutRepository;
        this.screenRepository = screenRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    private Screen getAuthorizedScreen(UUID userId, UUID screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"
                ));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {

            throw new AccessDeniedException(
                    "You are not authorized to manage this screen."
            );
        }

        return screen;
    }

    public List<Layout> getLayoutsByScreen(
            UUID userId,
            UUID screenId
    ) {
        getAuthorizedScreen(userId, screenId);

        return layoutRepository.findAllByScreenIdOrderByVersionDesc(screenId);
    }

    public Layout getLayoutById(
            UUID userId,
            UUID screenId,
            UUID layoutId
    ) {
        getAuthorizedScreen(userId, screenId);

        return layoutRepository
                .findByLayoutIdAndScreenId(layoutId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Layout not found for this screen"
                ));
    }

    @Transactional
    public Layout createLayout(
            UUID userId,
            UUID screenId,
            String layoutConfig,
            String modelUrl
    ) {
        getAuthorizedScreen(userId, screenId);

        int nextVersion = layoutRepository
                .findTopByScreenIdOrderByVersionDesc(screenId)
                .map(layout -> layout.getVersion() + 1)
                .orElse(1);

        Layout layout = new Layout(
                screenId,
                nextVersion,
                layoutConfig,
                modelUrl
        );

        return layoutRepository.save(layout);
    }

    @Transactional
    public Layout activateLayout(
            UUID userId,
            UUID screenId,
            UUID layoutId
    ) {
        getAuthorizedScreen(userId, screenId);

        Layout layout = getLayoutById(userId, screenId, layoutId);

        layoutRepository.findByScreenIdAndIsActiveTrue(screenId)
                .ifPresent(activeLayout -> {
                    activeLayout.deactivate();
                    layoutRepository.saveAndFlush(activeLayout);
                });

        layout.activate();

        return layoutRepository.save(layout);
    }

    public Layout getActiveLayout(
            UUID userId,
            UUID screenId
    ) {
        getAuthorizedScreen(userId, screenId);

        return layoutRepository
                .findByScreenIdAndIsActiveTrue(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No active layout found for this screen"
                ));
    }
}