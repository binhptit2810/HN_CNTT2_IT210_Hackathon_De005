package com.attraction.hnk24cntt2dangthanhbinh_005.repository;

import com.attraction.hnk24cntt2dangthanhbinh_005.model.Attraction;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class AttractionRepository {

    private final Map<Long, Attraction> attractionStore = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public List<Attraction> findAll() {
        return attractionStore.values().stream().sorted(Comparator.comparing(Attraction::getId)).toList();
    }

    public List<Attraction> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        List<Attraction> results = new ArrayList<>();

        for (Attraction attraction : attractionStore.values()) {
            String name = attraction.getName() == null ? "" : attraction.getName().toLowerCase(Locale.ROOT);
            String location = attraction.getLocation() == null ? "" : attraction.getLocation().toLowerCase(Locale.ROOT);
            if (name.contains(normalizedKeyword) || location.contains(normalizedKeyword)) {
                results.add(attraction);
            }
        }

        return results;
    }

    public Optional<Attraction> findById(Long id) {
        return Optional.ofNullable(attractionStore.get(id));
    }

    public Attraction save(Attraction attraction) {
        if (attraction.getId() == null) {
            attraction.setId(idSequence.incrementAndGet());
        }
        attractionStore.put(attraction.getId(), attraction);
        return attraction;
    }

    public void deleteById(Long id) {
        attractionStore.remove(id);
    }
}

