package kz.testing.util;

/** Енгізілген мәліметтерді тексеру утилитасы. */
public final class ValidationUtil {
    private ValidationUtil() {}

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void requireText(String value, String fieldName) {
        if (isBlank(value)) throw new IllegalArgumentException(fieldName + " бос болмауы керек");
    }

    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) throw new IllegalArgumentException(fieldName + " 0-ден үлкен болуы керек");
    }
}
