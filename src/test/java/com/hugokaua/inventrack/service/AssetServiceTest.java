package com.hugokaua.inventrack.service;

import com.hugokaua.inventrack.InMemoryAssetRepository;
import com.hugokaua.inventrack.exception.AssetNotFoundException;
import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.model.AssetStatus;
import com.hugokaua.inventrack.model.AssetType;
import com.hugokaua.inventrack.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AssetServiceTest {

    private AssetService service;

    @BeforeEach
    void setUp() {
        Repository<Asset, String> repo = new InMemoryAssetRepository();
        service = new AssetService(repo);
    }

    @Test
    void registerAndListReturnsAssetsSortedByName() {
        service.registerAsset("Notebook A", AssetType.NOTEBOOK, AssetStatus.ATIVO, "Sala 1", "SN1", null);
        service.registerAsset("Impressora B", AssetType.IMPRESSORA, AssetStatus.EM_ESTOQUE, "Estoque", "SN2", null);

        List<Asset> all = service.listAll();

        assertEquals(2, all.size());
        assertEquals("Impressora B", all.get(0).getName());
    }

    @Test
    void searchIsCaseInsensitiveAndMatchesLocation() {
        service.registerAsset("Notebook Dell", AssetType.NOTEBOOK, AssetStatus.ATIVO, "Sala TI", "XYZ123", null);

        assertEquals(1, service.search("dell").size());
        assertEquals(1, service.search("sala ti").size());
        assertTrue(service.search("inexistente").isEmpty());
    }

    @Test
    void updateStatusChangesAssetStatus() {
        Asset created = service.registerAsset("Switch", AssetType.SWITCH, AssetStatus.EM_ESTOQUE, null, null, null);

        Asset updated = service.updateStatus(created.getId(), AssetStatus.ATIVO);

        assertEquals(AssetStatus.ATIVO, updated.getStatus());
    }

    @Test
    void removeDeletesAssetFromRepository() {
        Asset created = service.registerAsset("Monitor", AssetType.MONITOR, AssetStatus.ATIVO, null, null, null);

        service.remove(created.getId());

        assertTrue(service.listAll().isEmpty());
    }

    @Test
    void findByIdThrowsWhenAssetDoesNotExist() {
        assertThrows(AssetNotFoundException.class, () -> service.findById("id-inexistente"));
    }

    @Test
    void countByTypeAndStatusAreCorrect() {
        service.registerAsset("A", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null);
        service.registerAsset("B", AssetType.NOTEBOOK, AssetStatus.EM_MANUTENCAO, null, null, null);
        service.registerAsset("C", AssetType.IMPRESSORA, AssetStatus.ATIVO, null, null, null);

        Map<AssetType, Long> byType = service.countByType();
        Map<AssetStatus, Long> byStatus = service.countByStatus();

        assertEquals(2L, byType.get(AssetType.NOTEBOOK));
        assertEquals(2L, byStatus.get(AssetStatus.ATIVO));
    }

    @Test
    void removeWithBlankIdIsRejectedAndKeepsInventory() {
        service.registerAsset("A", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null);
        service.registerAsset("B", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null);

        assertThrows(IllegalArgumentException.class, () -> service.remove(""));
        assertEquals(2, service.listAll().size());
    }

    @Test
    void ambiguousPrefixIsRejectedAndUniquePrefixWorks() {
        Repository<Asset, String> repo = new InMemoryAssetRepository();
        AssetService prefixed = new AssetService(repo);
        repo.save(new Asset("abc1", "A", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null));
        repo.save(new Asset("abc2", "B", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null));

        assertThrows(IllegalArgumentException.class, () -> prefixed.remove("abc"));
        assertEquals(2, prefixed.listAll().size());

        prefixed.remove("abc2");
        assertEquals("A", prefixed.listAll().get(0).getName());
    }

    @Test
    void registeringAssetWithBlankNameThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                service.registerAsset("  ", AssetType.NOTEBOOK, AssetStatus.ATIVO, null, null, null));
    }
}
