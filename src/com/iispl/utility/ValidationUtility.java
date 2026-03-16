package com.iispl.utility;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class ValidationUtility {

    private ValidationUtility() { // it blocks instantiation and prevents creating objects
    }

    // no any text or string field should be blank or not empty or no white spaces
    public static String requireNonBlank(String s, String field) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must be non-blank");
        }
        return s.trim();
    }

    // it is used for validating bigdecimal is not null and it is a positive number
    public static BigDecimal requireNonNullAmount(BigDecimal v, String field) {
        Objects.requireNonNull(v, field + " cannot be null");

        if (v.signum() <= 0) {
            throw new IllegalArgumentException(field + " must be > 0");
        }

        return v;
    }

    //Generics are used any object type will works and validating enum dates objects that it should not be null
    public static <T> T requireNonNull(T obj, String field) {
        return Objects.requireNonNull(obj, field + " cannot be null");
    }

    // validates bank account formate must be 10 to 18 digitd only
    public static String requireValidAccount(String acc, String field) {

        requireNonBlank(acc, field);

        if (!acc.matches("\\d{10,18}")) {
            throw new IllegalArgumentException(field + " must contain 10-18 digits");
        }

        return acc;
    }
    
 // You can add a validator for UUID format
    public static String requireValidUUID(String id, String field) {
        requireNonBlank(id, field);
        try {
            UUID.fromString(id); // throws if invalid format
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(field + " must be a valid UUID");
        }
        return id;
    }
    
    

}