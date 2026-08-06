package com.hugokaua.inventrack.repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de repositório — permite trocar a persistência
 * (arquivo, memória, banco de dados) sem alterar a camada de serviço.
 */
public interface Repository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
    void saveAll(List<T> entities);
}
