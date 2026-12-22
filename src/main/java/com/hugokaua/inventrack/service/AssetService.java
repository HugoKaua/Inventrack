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

    /**
     * Busca pelo ID completo ou pelo início dele. Recusa ID vazio e prefixo
     * que sirva para mais de um ativo, para nunca alterar o ativo errado.
     */
    public Asset findById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID não pode ser vazio");
        }
        return repository.findById(id).orElseGet(() -> findByIdPrefix(id));
    }

    private Asset findByIdPrefix(String prefix) {
        List<Asset> matches = repository.findAll().stream()
                .filter(a -> a.getId().startsWith(prefix))
                .collect(Collectors.toList());
        if (matches.isEmpty()) {
            throw new AssetNotFoundException(prefix);
        }
        if (matches.size() > 1) {
            throw new IllegalArgumentException(
                    "\"" + prefix + "\" corresponde a " + matches.size() + " ativos, informe mais caracteres do ID");
        }
        return matches.get(0);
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
        repository.deleteById(findById(id).getId());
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
