package ru.edu.pr05;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        runUnitChecks();
        runDataDriven();
        runInteractive();

        System.out.println("\nИТОГО: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) System.exit(1);
    }

    private static void runUnitChecks() {
        LocalDate d1 = LocalDate.of(2026, 10, 10);
        LocalDate d2 = LocalDate.of(2026, 10, 12);
        LocalDate d3 = LocalDate.of(2026, 10, 15);

        // Конструктор (3)
        check("Create/valid", new BusinessTrip("T1", d1, d2).getStatus() == TripStatus.DRAFT);
        expectThrow("Create/blank-id", () -> new BusinessTrip("", d1, d2), "id");
        expectThrow("Create/start>end", () -> new BusinessTrip("T1", d2, d1), "after");

        // Переходы (7)
        BusinessTrip t1 = new BusinessTrip("T1", d1, d2);
        t1.submit();
        check("Submit/valid", t1.getStatus() == TripStatus.SUBMITTED);
        expectThrow("Submit/twice", t1::submit, "submit");

        BusinessTrip t2 = new BusinessTrip("T2", d1, d2);
        t2.submit();
        t2.approve();
        check("Approve/valid", t2.getStatus() == TripStatus.APPROVED);

        BusinessTrip t3 = new BusinessTrip("T3", d1, d2);
        t3.submit();
        t3.reject("Слишком короткая причина"); // 23 символа
        check("Reject/valid", t3.getStatus() == TripStatus.REJECTED);

        BusinessTrip t4 = new BusinessTrip("T4", d1, d2);
        t4.submit();
        expectThrow("Reject/short-reason", () -> t4.reject("123"), "10 characters");

        BusinessTrip t5 = new BusinessTrip("T5", d1, d2);
        t5.cancel();
        check("Cancel/from-draft", t5.getStatus() == TripStatus.CANCELLED);

        BusinessTrip t6 = new BusinessTrip("T6", d1, d2);
        t6.submit();
        t6.approve();
        t6.complete(d3);
        check("Complete/valid", t6.getStatus() == TripStatus.COMPLETED);

        BusinessTrip t7 = new BusinessTrip("T7", d1, d2);
        t7.submit();
        t7.approve();
        expectThrow("Complete/early", () -> t7.complete(d1), "before end date");

        // Часть А (1)
        check("PartA/Description", new BusinessTrip("T8", d1, d2).getStatusDescription().equals("Черновик"));

        // Часть Б (1)
        check("PartB/Active", new BusinessTrip("T9", d1, d2).isActive() == true);
    }

    private static void runDataDriven() {
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            System.out.println("SKIP data-driven: файл " + csv + " не найден");
            return;
        }
        int idx = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csv.toFile()))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }
                if (line.isBlank()) continue;
                idx++;
                String[] cols = line.split(";", -1);
                if (cols.length < 4) continue;
                try {
                    String id = cols[0];
                    LocalDate start = LocalDate.parse(cols[1]);
                    LocalDate end = LocalDate.parse(cols[2]);
                    String action = cols[3];

                    BusinessTrip trip = new BusinessTrip(id, start, end);
                    switch (action) {
                        case "SUBMIT" -> trip.submit();
                        case "APPROVE" -> trip.approve();
                        case "REJECT" -> trip.reject("Standard rejection reason");
                        case "CANCEL" -> trip.cancel();
                        case "COMPLETE" -> trip.complete(LocalDate.parse("2026-12-31"));
                        default -> throw new IllegalArgumentException("Unknown action: " + action);
                    }
                    pass("data/" + idx + " (action: " + action + ")");
                } catch (Exception e) {
                    // Ожидаемая ошибка для T-02 (start > end)
                    if (idx == 2 && e.getMessage().contains("after")) {
                        pass("data/" + idx + " (ожидаемая ошибка)");
                    } else {
                        fail("data/" + idx + ": " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            fail("data-driven: " + e.getMessage());
        }
    }

    private static void runInteractive() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\nИнтерактивный режим. Введите (id;start;end;action) или 'exit':");
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line)) break;
            String[] parts = line.split(";");
            if (parts.length != 4) {
                System.out.println("Ожидается 4 параметра: id;start;end;action");
                continue;
            }
            try {
                BusinessTrip trip = new BusinessTrip(parts[0], LocalDate.parse(parts[1]), LocalDate.parse(parts[2]));
                String action = parts[3].toUpperCase();
                switch (action) {
                    case "SUBMIT" -> trip.submit();
                    case "APPROVE" -> trip.approve();
                    case "REJECT" -> trip.reject("Standard rejection reason");
                    case "CANCEL" -> trip.cancel();
                    case "COMPLETE" -> trip.complete(LocalDate.parse("2026-12-31"));
                }
                System.out.println("  Успешно! Статус: " + trip.getStatus());
            } catch (Exception e) {
                System.out.println("  Ошибка: " + e.getMessage());
            }
        }
    }

    private static void pass(String name) { passed++; System.out.println("PASS " + name); }
    private static void fail(String name) { failed++; System.out.println("FAIL " + name); }
    private static void check(String name, boolean cond) { if (cond) pass(name); else fail(name); }

    private interface ThrowingRunnable { void run() throws Exception; }

    private static void expectThrow(String name, ThrowingRunnable r, String keyword) {
        try {
            r.run();
            fail(name + " (ожидалось исключение)");
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.toLowerCase().contains(keyword.toLowerCase())) {
                pass(name);
            } else {
                fail(name + " (ожидалось '" + keyword + "', получено: " + msg + ")");
            }
        }
    }
}
