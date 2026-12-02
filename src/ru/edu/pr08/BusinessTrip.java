package ru.edu.pr05;

import java.time.LocalDate;

public class BusinessTrip {
    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;

    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        // TODO 1: Проверка инвариантов (R1, R2)
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("start date cannot be after end date");
        }
        this.id = id;
        this.start = start;
        this.end = end;
    }

    public void submit() {
        // TODO 2: DRAFT -> SUBMITTED (R3)
        if (status != TripStatus.DRAFT) {
            throw new IllegalStateException("Cannot submit from status " + status);
        }
        status = TripStatus.SUBMITTED;
    }

    public void approve() {
        // TODO 3: SUBMITTED -> APPROVED (R5)
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Cannot approve from status " + status);
        }
        status = TripStatus.APPROVED;
    }

    public void reject(String reason) {
        // TODO 4: SUBMITTED -> REJECTED с причиной >= 10 символов (R5, R6)
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Cannot reject from status " + status);
        }
        if (reason == null || reason.trim().length() < 10) {
            throw new IllegalArgumentException("rejectionReason must be at least 10 characters");
        }
        this.rejectionReason = reason;
        status = TripStatus.REJECTED;
    }

    public void cancel() {
        // TODO 5: DRAFT, SUBMITTED, APPROVED -> CANCELLED (R7)
        if (status == TripStatus.COMPLETED || status == TripStatus.REJECTED || status == TripStatus.CANCELLED) {
            throw new IllegalStateException("Cannot cancel from terminal status " + status);
        }
        status = TripStatus.CANCELLED;
    }

    public void complete(LocalDate today) {
        // TODO 6: APPROVED -> COMPLETED с проверкой даты (R8, R9)
        if (status != TripStatus.APPROVED) {
            throw new IllegalStateException("Cannot complete from status " + status);
        }
        if (today == null || today.isBefore(end)) {
            throw new IllegalArgumentException("Cannot complete before end date " + end);
        }
        status = TripStatus.COMPLETED;
    }

    // ================= ЧАСТЬ А (Вариант 1) =================
    // Метод для получения текстового описания статуса
    public String getStatusDescription() {
        return switch (status) {
            case DRAFT -> "Черновик";
            case SUBMITTED -> "На согласовании";
            case APPROVED -> "Одобрена";
            case REJECTED -> "Отклонена";
            case CANCELLED -> "Отменена";
            case COMPLETED -> "Завершена";
        };
    }

    // ================= ЧАСТЬ Б (Вариант 1) =================
    // Проверка, является ли заявка активной
    public boolean isActive() {
        return status == TripStatus.DRAFT || status == TripStatus.SUBMITTED || status == TripStatus.APPROVED;
    }

    // Геттеры
    public String getId() { return id; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
    public TripStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
}