package com.cineverse.backend.theatre.service;

import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.repository.LayoutRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LayoutService {

    private final LayoutRepository layoutRepository;

    public LayoutService(LayoutRepository layoutRepository) {
        this.layoutRepository = layoutRepository;
    }

    public List<Layout> getLayoutsByScreen(UUID screenId) {
        return layoutRepository.findAllByScreenIdOrderByVersionDesc(screenId);
    }

    public Layout getLayoutById(UUID screenId, UUID layoutId) {
        return layoutRepository
                .findByLayoutIdAndScreenId(layoutId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Layout not found for this screen"));
    }

    @Transactional
    public Layout createLayout(
            UUID screenId,
            String layoutConfig,
            String modelUrl) {
        int nextVersion = layoutRepository
                .findTopByScreenIdOrderByVersionDesc(screenId)
                .map(layout -> layout.getVersion() + 1)
                .orElse(1);

        Layout layout = new Layout(
                screenId,
                nextVersion,
                layoutConfig,
                modelUrl);

        return layoutRepository.save(layout);
    }

    public Layout getActiveLayout(UUID screenId) {
        return layoutRepository
                .findByScreenIdAndIsActiveTrue(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No active layout found for this screen"));
    }

    @Transactional
    public Layout activateLayout(UUID screenId, UUID layoutId) {

        Layout layout = getLayoutById(screenId, layoutId);

        layoutRepository.findByScreenIdAndIsActiveTrue(screenId)
                .ifPresent(activeLayout -> {
                    activeLayout.deactivate();
                    layoutRepository.save(activeLayout);
                });

        layout.activate();

        return layoutRepository.save(layout);
    }

}