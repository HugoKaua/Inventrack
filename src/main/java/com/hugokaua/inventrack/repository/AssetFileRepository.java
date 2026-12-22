package com.hugokaua.inventrack.repository;

import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.model.AssetStatus;
import com.hugokaua.inventrack.model.AssetType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementação de {@link Repository} que persiste os ativos em um arquivo
 * CSV simples. Usa apenas a biblioteca padrão do Java (sem dependências
 * externas), pra manter o projeto fácil de rodar em qualquer máquina.
 */
public class AssetFileRepository implements Repository<Asset, String> {

    private static final String HEADER = "id,name,type,status,location,serialNumber,acquisitionDate";
    private final Path filePath;
    private List<Asset> cache;

    public AssetFileRepository(Path filePath) {
        this.filePath = filePath;
        this.cache = new ArrayList<>(load());
    }

    private List<Asset> load() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<Asset> result = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) { // pula o header
                String line = lines.get(i);
                if (line.isBlank()) continue;
                result.add(parseLine(line));
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo de inventário: " + filePath, e);
        }
    }

    private Asset parseLine(String line) {
        String[] fields = splitCsv(line);
        String id = fields[0];
        String name = fields[1];
        AssetType type = AssetType.valueOf(fields[2]);
        AssetStatus status = AssetStatus.valueOf(fields[3]);
        String location = fields[4].isEmpty() ? null : fields[4];
        String serial = fields[5].isEmpty() ? null : fields[5];
        LocalDate date = fields[6].isEmpty() ? null : LocalDate.parse(fields[6]);
        return new Asset(id, name, type, status, location, serial, date);
    }

    private void persist() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            for (Asset a : cache) {
                lines.add(String.join(",",
                        a.getId(),
                        escape(a.getName()),
                        a.getType().name(),
                        a.getStatus().name(),
                        escape(nullToEmpty(a.getLocation())),
                        escape(nullToEmpty(a.getSerialNumber())),
                        a.getAcquisitionDate() == null ? "" : a.getAcquisitionDate().toString()
                ));
            }
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao salvar o arquivo de inventário: " + filePath, e);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String escape(String s) {
        String clean = s.replace("\r", " ").replace("\n", " ");
        if (clean.contains(",") || clean.contains("\"")) {
            return "\"" + clean.replace("\"", "\"\"") + "\"";
        }
        return clean;
    }

    /** Separa uma linha CSV respeitando campos entre aspas (RFC 4180). */
    private static String[] splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    @Override
    public Asset save(Asset entity) {
        cache.removeIf(a -> a.getId().equals(entity.getId()));
        cache.add(entity);
        persist();
        return entity;
    }

    @Override
    public Optional<Asset> findById(String id) {
        return cache.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public List<Asset> findAll() {
        return cache.stream().collect(Collectors.toUnmodifiableList());
    }

    @Override
    public void deleteById(String id) {
        boolean removed = cache.removeIf(a -> a.getId().equals(id));
        if (removed) {
            persist();
        }
    }

    @Override
    public void saveAll(List<Asset> entities) {
        for (Asset a : entities) {
            cache.removeIf(existing -> existing.getId().equals(a.getId()));
            cache.add(a);
        }
        persist();
    }
}
