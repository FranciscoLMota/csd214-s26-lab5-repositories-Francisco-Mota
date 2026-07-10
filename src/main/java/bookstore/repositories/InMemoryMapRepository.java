package bookstore.repositories;

import bookstore.entities.ProductEntity;

import java.util.*;

/**
 * REFERENCE IMPLEMENTATION: InMemoryMapRepository.
 * Uses a linear ArrayList structure, demonstrating O(n) search time-complexity [6].
 */
public class InMemoryMapRepository implements IRepository<ProductEntity> {
    private final List<ProductEntity> list = new ArrayList<>();
    private final Map<Long, ProductEntity> map = new HashMap<>();
    private Long idCounter = 1L; // Simulated auto-increment primary key counter

    @Override
    public ProductEntity save(ProductEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Cannot save a null entity.");
        }

        // 1. Assign ID if it's a new entity (mimicking MySQL AUTO_INCREMENT)
        if (entity.getId() == null) {
            entity.setId(idCounter++);

            map.put(entity.getId(), entity);

        } else {

            // 2. Upsert Strategy: If the entity has an ID, find and replace it
            if(map.containsKey(entity.getId())) {
                map.replace(entity.getId(), entity);
            } else {
                map.put(entity.getId(), entity);
            }

        }
        return entity;
    }

    @Override
    public ProductEntity findById(Long id) {
        if (id == null) {
            return null;
        }

        // Linear O(n) search: Evaluates every element sequentially until a match is found
        if(map.containsKey(id)) {
            return map.get(id);
        }
        return null; // ID not present in list
    }

    @Override
    public ProductEntity findByProductId(String productId) {
        if (productId == null) {
            return null;
        }

        return map.values()
                .stream()
                .filter(product -> productId.equals(product.getProductId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<ProductEntity> findAll() {
        // Return a shallow copy of the list to preserve encapsulation of internal list
        return new ArrayList<>(map.values());
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            return;
        }

        // Linear O(n) search to find the matching primary key and drop it
        if(map.containsKey(id)){
            map.remove(id);
        }
    }

    @Override
    public long count() {
        return map.size();
    }

    @Override
    public int deleteAll() {
        int itemsDeleted = map.size();
        map.clear();
        return itemsDeleted;
    }

    @Override
    public String getDataSourceType() {
        return "VOLATILE RAM (HashMap - Indexed Search)";
    }

    @Override
    public void close() {
        System.out.println("Volatile memory cleared (InMemoryMapRepository).");
    }
}
