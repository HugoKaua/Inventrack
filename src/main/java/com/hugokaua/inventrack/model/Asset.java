package com.hugokaua.inventrack.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Representa um ativo de TI no inventário (notebook, impressora, switch, etc).
 */
public class Asset {

    private final String id;
    private String name;
    private AssetType type;
    private AssetStatus status;
    private String location;
    private String serialNumber;
    private LocalDate acquisitionDate;

    public Asset(String name, AssetType type, AssetStatus status, String location,
                 String serialNumber, LocalDate acquisitionDate) {
        this(UUID.randomUUID().toString(), name, type, status, location, serialNumber, acquisitionDate);
    }

    public Asset(String id, String name, AssetType type, AssetStatus status, String location,
                 String serialNumber, LocalDate acquisitionDate) {
        this.id = Objects.requireNonNull(id, "id não pode ser nulo");
        this.name = validateName(name);
        this.type = Objects.requireNonNull(type, "type não pode ser nulo");
        this.status = Objects.requireNonNull(status, "status não pode ser nulo");
        this.location = location;
        this.serialNumber = serialNumber;
        this.acquisitionDate = acquisitionDate;
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nome do ativo não pode ser vazio");
        }
        return name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public AssetType getType() {
        return type;
    }

    public void setType(AssetType type) {
        this.type = Objects.requireNonNull(type);
    }

    public AssetStatus getStatus() {
        return status;
    }

    public void setStatus(AssetStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public LocalDate getAcquisitionDate() {
        return acquisitionDate;
    }

    public void setAcquisitionDate(LocalDate acquisitionDate) {
        this.acquisitionDate = acquisitionDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asset)) return false;
        Asset asset = (Asset) o;
        return id.equals(asset.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %-20s tipo=%-12s status=%-14s local=%-15s serial=%-15s aquisicao=%s",
                id.substring(0, Math.min(8, id.length())), name, type, status,
                location == null ? "-" : location,
                serialNumber == null ? "-" : serialNumber,
                acquisitionDate == null ? "-" : acquisitionDate
        );
    }
}
