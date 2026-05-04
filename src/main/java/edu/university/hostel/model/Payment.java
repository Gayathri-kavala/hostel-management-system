package edu.university.hostel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Payment(
        int id,
        String personId,
        String billType,
        BigDecimal amount,
        LocalDate paidOn
) {
    public Payment withId(int newId) {
        return new Payment(newId, personId, billType, amount, paidOn);
    }
}
