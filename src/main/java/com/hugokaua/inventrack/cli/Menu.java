package com.hugokaua.inventrack.cli;

import com.hugokaua.inventrack.exception.AssetNotFoundException;
import com.hugokaua.inventrack.model.Asset;
import com.hugokaua.inventrack.model.AssetStatus;
import com.hugokaua.inventrack.model.AssetType;
import com.hugokaua.inventrack.repository.AssetFileRepository;
import com.hugokaua.inventrack.repository.Repository;
import com.hugokaua.inventrack.service.AssetService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Menu {

    private final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private final AssetService service;

    public Menu(AssetService service) {
        this.service = service;
    }

    public static void main(String[] args) {
        // Força saída em UTF-8 independente da configuração do terminal do
        // usuário (evita acentos quebrados em alguns terminais Windows/Linux).
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        Path dataFile = Path.of(args.length > 0 ? args[0] : "inventario.csv");
        Repository<Asset, String> repository = new AssetFileRepository(dataFile);
        AssetService service = new AssetService(repository);
        new Menu(service).run();
    }

    public void run() {
        System.out.println("=== InvenTrack — Gerenciador de Inventário de TI ===");
        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1" -> registerAsset();
                    case "2" -> listAll();
                    case "3" -> searchAssets();
                    case "4" -> updateStatus();
                    case "5" -> removeAsset();
                    case "6" -> showSummary();
                    case "0" -> running = false;
                    default -> System.out.println("Opção inválida.\n");
                }
            } catch (AssetNotFoundException e) {
                System.out.println("Erro: " + e.getMessage() + "\n");
            } catch (IllegalArgumentException e) {
                System.out.println("Entrada inválida: " + e.getMessage() + "\n");
            }
        }
        System.out.println("Até mais!");
    }

    private void printMenu() {
        System.out.println("""
                ------------------------------------
                1. Cadastrar ativo
                2. Listar todos os ativos
                3. Buscar ativo (nome/local/serial)
                4. Atualizar status de um ativo
                5. Remover ativo
                6. Resumo do inventário
                0. Sair
                ------------------------------------
                Escolha uma opção:""");
    }

    private void registerAsset() {
        System.out.print("Nome do ativo: ");
        String name = scanner.nextLine().trim();

        AssetType type = promptEnum("Tipo", AssetType.values());
        AssetStatus status = promptEnum("Status", AssetStatus.values());

        System.out.print("Localização (ex: Sala 3, Estoque) [opcional]: ");
        String location = blankToNull(scanner.nextLine().trim());

        System.out.print("Número de série [opcional]: ");
        String serial = blankToNull(scanner.nextLine().trim());

        System.out.print("Data de aquisição (AAAA-MM-DD) [opcional]: ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = null;
        if (!dateStr.isBlank()) {
            try {
                date = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida, ignorando.");
            }
        }

        Asset created = service.registerAsset(name, type, status, location, serial, date);
        System.out.println("Ativo cadastrado com sucesso:");
        System.out.println(created);
        System.out.println();
    }

    private <E extends Enum<E>> E promptEnum(String label, E[] values) {
        while (true) {
            System.out.println(label + ":");
            for (int i = 0; i < values.length; i++) {
                System.out.printf("  %d) %s%n", i + 1, values[i]);
            }
            System.out.print("Escolha: ");
            String input = scanner.nextLine().trim();
            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx >= 0 && idx < values.length) {
                    return values[idx];
                }
            } catch (NumberFormatException ignored) {
                // cai no aviso abaixo
            }
            System.out.println("Opção inválida, tente novamente.");
        }
    }

    private String blankToNull(String s) {
        return s.isBlank() ? null : s;
    }

    private void listAll() {
        List<Asset> assets = service.listAll();
        if (assets.isEmpty()) {
            System.out.println("Nenhum ativo cadastrado ainda.\n");
            return;
        }
        assets.forEach(System.out::println);
        System.out.println("Total: " + assets.size() + " ativo(s)\n");
    }

    private void searchAssets() {
        System.out.print("Termo de busca: ");
        String term = scanner.nextLine().trim();
        List<Asset> results = service.search(term);
        if (results.isEmpty()) {
            System.out.println("Nada encontrado.\n");
            return;
        }
        results.forEach(System.out::println);
        System.out.println();
    }

    private void updateStatus() {
        System.out.print("ID (ou início do ID) do ativo: ");
        String id = scanner.nextLine().trim();
        AssetStatus newStatus = promptEnum("Novo status", AssetStatus.values());
        Asset updated = service.updateStatus(id, newStatus);
        System.out.println("Atualizado: " + updated + "\n");
    }

    private void removeAsset() {
        System.out.print("ID (ou início do ID) do ativo a remover: ");
        String id = scanner.nextLine().trim();
        service.remove(id);
        System.out.println("Ativo removido.\n");
    }

    private void showSummary() {
        Map<AssetType, Long> byType = service.countByType();
        Map<AssetStatus, Long> byStatus = service.countByStatus();

        System.out.println("--- Resumo por tipo ---");
        byType.forEach((type, count) -> System.out.printf("%-14s %d%n", type, count));

        System.out.println("--- Resumo por status ---");
        byStatus.forEach((status, count) -> System.out.printf("%-14s %d%n", status, count));

        System.out.println("Total geral: " + service.listAll().size() + "\n");
    }
}
