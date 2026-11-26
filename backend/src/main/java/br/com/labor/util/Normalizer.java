package br.com.labor.util;

import br.com.labor.validator.BrazilianDocuments;
import java.util.Locale;

/** Canonical forms persisted in the database (lookups and unique checks rely on them). */
public final class Normalizer {

    private Normalizer() {
    }

    public static String email(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    /** The legacy input mask prefixed usernames with "@"; it is stored without it. */
    public static String username(String value) {
        return value == null ? null : value.trim().replaceFirst("^@+", "").toLowerCase(Locale.ROOT);
    }

    public static String digits(String value) {
        return value == null ? null : BrazilianDocuments.digitsOnly(value);
    }

    public static String text(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String state(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
