package com.hugokaua.inventrack.service;

import com.hugokaua.inventrack.exception.AssetNotFoundException;
import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.model.AssetStatus;
import com.hugokaua.inventrack.model.AssetType;
import com.hugokaua.inventrack.repository.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Camada de regras de negócio do inventário. Não conhece detalhes de
 * persistência (isso fica no Repository) nem de interface (isso fica no CLI).
 */
public class AssetService {

    private final Repository<Asset, String> repository;

    public AssetService(Repository<Asset, String> repository) {
        this.repository = repository;
    }

    public Asset registerAsset(String name, AssetType type, AssetStatus status,
                                String location, String serialNumber, LocalDate acquisitionDate) {
        Asset asset = new Asset(name, type, status, location, serialNumber, acquisitionDate);
        return repository.save(asset);
    }

    public List<Asset> listAll() {
        return repository.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .collect(Collectors.toList());
    }

    public Asset findById(String id) {
        return repository.findById(id).orElseThrow(() -> new AssetNotFoundException(id));
    }

    public List<Asset> findByType(AssetType type) {
        return repository.findAll().stream()
                .filter(a -> a.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Asset> findByStatus(AssetStatus status) {
        return repository.findAll().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Asset> search(String term) {
        String lower = term.toLowerCase();
        return repository.findAll().stream()
                .filter(a -> a.getName().toLowerCase().contains(lower)
                        || (a.getLocation() != null && a.getLocation().toLowerCase().contains(lower))
                        || (a.getSerialNumber() != null && a.getSerialNumber().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
    }

    public Asset updateStatus(String id, AssetStatus newStatus) {
        Asset asset = findById(id);
        asset.setStatus(newStatus);
        return repository.save(asset);
    }

    public void remove(String id) {
        findById(id); // valida que existe (lança AssetNotFoundException se não)
        repository.deleteById(id);
    }

    public Map<AssetType, Long> countByType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Asset::getType, Collectors.counting()));
    }

    public Map<AssetStatus, Long> countByStatus() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Asset::getStatus, Collectors.counting()));
    }
}
