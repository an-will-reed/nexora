package smartappliance.db;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Input validation shared by the screens. Throws IllegalArgumentException with a friendly message. */
public final class Validate {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+][0-9 -]{6,13}$");

    private Validate() { }

    public static String text(String label, String v, int max) {
        String s = v == null ? "" : v.trim();
        if (s.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        if (s.length() > max) throw new IllegalArgumentException(label + " must be at most " + max + " characters.");
        return s;
    }

    public static String optional(String label, String v, int max) {
        String s = v == null ? "" : v.trim();
        if (s.length() > max) throw new IllegalArgumentException(label + " must be at most " + max + " characters.");
        return s.isEmpty() ? null : s;
    }

    public static String email(String v) {
        String s = text("Email", v, 120).toLowerCase();
        if (!EMAIL.matcher(s).matches()) throw new IllegalArgumentException("Please enter a valid email address.");
        return s;
    }

    public static String phone(String label, String v) {
        String s = text(label, v, 15);
        if (!PHONE.matcher(s).matches()) throw new IllegalArgumentException("Please enter a valid " + label.toLowerCase() + " (7 to 14 digits).");
        return s;
    }

    public static void password(String v) {
        if (v == null || v.length() < 8) throw new IllegalArgumentException("Password must be at least 8 characters.");
        boolean letter = v.chars().anyMatch(Character::isLetter);
        boolean digit = v.chars().anyMatch(Character::isDigit);
        if (!letter || !digit) throw new IllegalArgumentException("Password must contain both letters and numbers.");
    }

    public static BigDecimal money(String label, String v) {
        try {
            BigDecimal d = new BigDecimal(text(label, v, 15).replace(",", ""));
            if (d.signum() < 0) throw new IllegalArgumentException(label + " cannot be negative.");
            if (d.compareTo(new BigDecimal("99999999.99")) > 0) throw new IllegalArgumentException(label + " is too large.");
            return d.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a number.");
        }
    }

    public static int integer(String label, String v, int min, int max) {
        try {
            int n = Integer.parseInt(text(label, v, 9));
            if (n < min || n > max) throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    /** Optional date in yyyy-MM-dd; must not be in the past. */
    public static LocalDate futureDate(String label, String v) {
        if (v == null || v.trim().isEmpty()) return null;
        try {
            LocalDate d = LocalDate.parse(v.trim());
            if (d.isBefore(LocalDate.now())) throw new IllegalArgumentException(label + " cannot be in the past.");
            return d;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " must be in YYYY-MM-DD format.");
        }
    }
}
