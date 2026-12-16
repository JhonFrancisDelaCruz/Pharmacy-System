package util;

import java.math.BigDecimal;

/** Input checks. Each method throws IllegalArgumentException with a message for the user. */
public class Validator {

    // Creates validator with the supplied values and prepares its required state.
    private Validator() {
    }

    // Checks that the value is present and returns its trimmed text.
    public static String required(String value, String field) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return text;
    }

    // Validates and converts the supplied text into a non-negative whole number.
    public static int wholeNumber(String value, String field) {
        String text = required(value, field);
        try {
            int number = Integer.parseInt(text);
            if (number >= 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // handled below
        }
        throw new IllegalArgumentException(field + " must be a whole number, 0 or higher.");
    }

    // Validates and converts the supplied text into a positive monetary amount.
    public static BigDecimal money(String value, String field) {
        String text = required(value, field);
        try {
            BigDecimal number = new BigDecimal(text);
            if (number.signum() > 0 && number.scale() <= 2 && number.compareTo(new BigDecimal("1000000")) < 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // handled below
        }
        throw new IllegalArgumentException(field + " must be a positive amount, for example 12.50.");
    }

    // Validates the supplied username value.
    public static String username(String value) {
        String text = required(value, "Username");
        if (!text.matches("[A-Za-z0-9_.]{4,50}")) {
            throw new IllegalArgumentException("Username must be 4 or more letters or numbers, without spaces.");
        }
        return text;
    }

    // Validates the supplied new password value.
    public static String newPassword(String password, String confirm) {
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("The passwords do not match.");
        }
        return password;
    }

    // Validates the supplied phone value.
    public static String phone(String value) {
        String text = required(value, "Phone");
        if (!text.matches("[0-9+()\\- ]{7,20}")) {
            throw new IllegalArgumentException("Phone must be 7 to 20 digits.");
        }
        return text;
    }
}
