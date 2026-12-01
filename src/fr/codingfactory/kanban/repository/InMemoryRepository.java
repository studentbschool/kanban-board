package fr.codingfactory.kanban.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    private final Map<ID, T> stockage = new LinkedHashMap<>();

    @Override
    public T save(T entite) {
        if (entite == null || entite.getId() == null) {
            throw new IllegalArgumentException("L'entité et son identifiant ne peuvent pas être null.");
        }
        stockage.put(entite.getId(), entite);
        return entite;
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stockage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(stockage.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filtre) {
        return stockage.values().stream().filter(filtre).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) {
            return false;
        }
        return stockage.remove(id) != null;
    }

    @Override
    public long count() {
        return stockage.size();
    }
}
