package com.campus.booking.manager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic resource manager that acts as an in-memory repository for domain objects.
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class ResourceManager<T> {

    private final Function<T, String> idExtractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public ResourceManager(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public synchronized void setAll(List<T> newItems) {
        this.items.clear();
        for (T item : newItems) {
            this.items.put(idExtractor.apply(item), item);
        }
    }

    public synchronized void add(T item) {
        this.items.put(idExtractor.apply(item), item);
    }

    public synchronized void remove(String id) {
        this.items.remove(id);
    }

    public synchronized T findById(String id) {
        return this.items.get(id);
    }

    public synchronized List<T> getAll() {
        return new ArrayList<>(this.items.values());
    }

    public synchronized List<T> filter(Predicate<T> criteria) {
        return this.items.values().stream()
                .filter(criteria)
                .collect(Collectors.toList());
    }
}
