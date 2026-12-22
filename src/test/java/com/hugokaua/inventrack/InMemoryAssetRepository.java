package com.hugokaua.inventrack;

import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repositório em memória usado apenas nos testes, sem tocar em disco. */
public class InMemoryAssetRepository implements Repository<Asset, String> {

    private final List<Asset> data = new ArrayList<>();

    @Override
    public Asset save(Asset entity) {
        data.removeIf(a -> a.getId().equals(entity.getId()));
        data.add(entity);
        return entity;
    }

    @Override
    public Optional<Asset> findById(String id) {
        return data.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public List<Asset> findAll() {
        return List.copyOf(data);
    }

    @Override
    public void deleteById(String id) {
        data.removeIf(a -> a.getId().equals(id));
    }

    @Override
    public void saveAll(List<Asset> entities) {
        entities.forEach(this::save);
    }
}
