package com.example.bankservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Passport model with identity details and validity dates.
 * Used for client identification and validation during bank operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Passport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identification number of the passport
     */
    String identicalNumber;

    /**
     * Name of the passport owner
     */
    String name;

    /**
     * Surname of the passport owner
     */
    String surname;

    /**
     * Registered address on the passport
     */
    String addressOfRegistration;

    /**
     * Birth date of the passport owner
     */
    LocalDate birthDate;

    /**
     * Date from which the passport is valid
     */
    LocalDate validFrom;

    /**
     * Date until which the passport is valid
     */
    LocalDate validTo;
}
