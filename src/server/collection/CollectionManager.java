package server.collection;

import common.model.Product;
import common.model.Location;
import java.util.*;
import java.util.stream.Collectors;

public class CollectionManager {
    private final LinkedHashSet<Product> collection;
    private long nextId;

    public CollectionManager() {
        this.collection = new LinkedHashSet<>();
        this.nextId = 1;
    }

    public CollectionManager(LinkedHashSet<Product> collection) {
        this.collection = collection != null ? collection : new LinkedHashSet<>();
        syncNextId();
    }

    private void syncNextId() {
        nextId = collection.stream()
                .mapToLong(Product::getId)
                .max()
                .orElse(0) + 1;
    }

    public long generateId() {
        return nextId++;
    }

    public LinkedHashSet<Product> getCollection() {
        return collection;
    }

    public List<Product> getSortedByLocation() {
        return collection.stream()
                .sorted(Comparator.comparing(p -> {
                    Location loc = p.getManufacturer().getPostalAddress().getTown();
                    return loc.getName() + loc.getX() + loc.getY() + loc.getZ();
                }))
                .collect(Collectors.toList());
    }

    public Optional<Product> findById(long id) {
        return collection.stream().filter(p -> p.getId() == id).findFirst();
    }

    public boolean add(Product product) {
        return collection.add(product);
    }

    public boolean removeById(long id) {
        return collection.removeIf(p -> p.getId() == id);
    }

    public void clear() {
        collection.clear();
    }

    public int size() {
        return collection.size();
    }

    public boolean isEmpty() {
        return collection.isEmpty();
    }

    public Optional<Product> findMax() {
        return collection.stream().max(Product::compareTo);
    }

    public Optional<Product> findMin() {
        return collection.stream().min(Product::compareTo);
    }

    public int removeGreater(Product threshold) {
        int before = collection.size();
        collection.removeIf(p -> p.compareTo(threshold) > 0);
        return before - collection.size();
    }

    public boolean addIfMax(Product product) {
        return findMax().map(max -> product.compareTo(max) > 0).orElse(true) && add(product);
    }

    public boolean addIfMin(Product product) {
        return findMin().map(min -> product.compareTo(min) < 0).orElse(true) && add(product);
    }

    public List<Product> filterByManufacturer(String name) {
        return collection.stream()
                .filter(p -> p.getManufacturer().getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Product> getDescending() {
        return collection.stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    public Set<Float> getUniqueCosts() {
        return collection.stream()
                .map(Product::getManufactureCost)
                .collect(Collectors.toSet());
    }
}