package com.hugokaua.inventrack.repository;

import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.model.AssetStatus;
import com.hugokaua.inventrack.model.AssetType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AssetFileRepositoryTest {

    @TempDir
    Path dir;

    @Test
    void dataSurvivesReloadIncludingCommasAndQuotes() {
        Path file = dir.resolve("inventario.csv");
        Asset asset = new Asset("Monitor 24\", preto", AssetType.MONITOR, AssetStatus.ATIVO,
                "Sala 1, mesa 3", "SN-1", LocalDate.of(2026, 1, 15));
        new AssetFileRepository(file).save(asset);

        Asset loaded = new AssetFileRepository(file).findById(asset.getId()).orElseThrow();

        assertEquals("Monitor 24\", preto", loaded.getName());
        assertEquals("Sala 1, mesa 3", loaded.getLocation());
        assertEquals(LocalDate.of(2026, 1, 15), loaded.getAcquisitionDate());
    }
}
