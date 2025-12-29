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
 * Client entity model with personal info, wallet, and passport.
 * Represents a bank customer who can open deposits or obtain credits.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the client
     */
    String id;

    /**
     * Client's first name
     */
    String name;

    /**
     * Client's surname/last name
     */
    String surname;

    /**
     * Client's address
     */
    String address;

    /**
     * Client's phone number
     */
    String phoneNumber;

    /**
     * Client's date of birth
     */
    LocalDate birthDate;

    /**
     * Client's wallet containing money for transactions
     */
    Wallet wallet;

    /**
     * Client's passport for identification and validation
     */
    Passport passport;
}
