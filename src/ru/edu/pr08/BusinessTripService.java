package ru.edu.pr05;

public class BusinessTripService {
    public BusinessTrip create(String id, java.time.LocalDate start, java.time.LocalDate end) {
        return new BusinessTrip(id, start, end);
    }
}