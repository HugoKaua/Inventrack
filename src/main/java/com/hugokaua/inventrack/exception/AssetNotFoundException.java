package com.hugokaua.inventrack.exception;

public class AssetNotFoundException extends RuntimeException {
    public AssetNotFoundException(String id) {
        super("Ativo não encontrado com id: " + id);
    }
}
