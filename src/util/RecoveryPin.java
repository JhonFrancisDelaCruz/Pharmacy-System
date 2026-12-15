package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** The Admin's 8-digit Recovery PIN, written as 4829-7310. */
public class RecoveryPin {

    private static final SecureRandom RANDOM = new SecureRandom();

    private RecoveryPin() {
    }

    /** A new random PIN such as 4829-7310. */
    // Performs generate as part of this class's responsibility.
    public static String generate() {
        String digits = String.format("%08d", RANDOM.nextInt(100_000_000));
        return digits.substring(0, 4) + "-" + digits.substring(4);
    }

    /** Keeps only the digits, so "4829 7310" and "4829-7310" mean the same PIN. */
    // Performs normalize as part of this class's responsibility.
    public static String normalize(String typed) {
        return typed == null ? "" : typed.replaceAll("[^0-9]", "");
    }

    // Checks is valid and returns whether the condition is satisfied.
    public static boolean isValid(String typed) {
        return normalize(typed).length() == 8;
    }

    /** Writes the .txt file the Admin keeps. */
    // Saves or updates to using the supplied values.
    public static void saveTo(Path file, String adminName, String pin) throws IOException {
        String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String text = "PharmaStock - Admin Recovery PIN\r\n"
                + "================================\r\n"
                + "Admin account : " + adminName + "\r\n"
                + "Recovery PIN  : " + pin + "\r\n"
                + "Created       : " + when + "\r\n\r\n"
                + "KEEP THIS PRIVATE. Anyone who has this PIN can reset the Admin password.\r\n"
                + "Store this file on a USB drive or print it and lock it away.\r\n"
                + "Do not leave it on the pharmacy computer.\r\n\r\n"
                + "This PIN works for one password reset. After a reset the system shows a\r\n"
                + "brand-new PIN, and this one stops working.\r\n";
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }
}
