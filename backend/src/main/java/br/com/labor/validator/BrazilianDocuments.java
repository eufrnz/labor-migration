package br.com.labor.validator;

/**
 * CPF/CNPJ check digits and normalization. Same algorithm as the legacy
 * {@code ValidaCpf}/{@code ValidaCnpj} rules.
 */
public final class BrazilianDocuments {

    private static final int[] CNPJ_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private BrazilianDocuments() {
    }

    public static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    public static boolean isValidCpf(String value) {
        String digits = digitsOnly(value);
        if (digits.length() != 11 || allSameDigit(digits)) {
            return false;
        }
        return cpfCheckDigit(digits, 9) == digitAt(digits, 9) && cpfCheckDigit(digits, 10) == digitAt(digits, 10);
    }

    public static boolean isValidCnpj(String value) {
        String digits = digitsOnly(value);
        if (digits.length() != 14 || allSameDigit(digits)) {
            return false;
        }
        return cnpjCheckDigit(digits, 12, 1) == digitAt(digits, 12) && cnpjCheckDigit(digits, 13, 0) == digitAt(digits, 13);
    }

    /** {@code 52998224725} → {@code 529.982.247-25}. */
    public static String formatCpf(String digits) {
        if (digits == null || digits.length() != 11) {
            return digits;
        }
        return digits.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    /** {@code 11222333000181} → {@code 11.222.333/0001-81}. */
    public static String formatCnpj(String digits) {
        if (digits == null || digits.length() != 14) {
            return digits;
        }
        return digits.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }

    /** {@code 11987654321} → {@code (11) 98765-4321}; 10 digits → {@code (11) 3333-4444}. */
    public static String formatPhone(String digits) {
        if (digits == null) {
            return null;
        }
        if (digits.length() == 11) {
            return digits.replaceFirst("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
        }
        if (digits.length() == 10) {
            return digits.replaceFirst("(\\d{2})(\\d{4})(\\d{4})", "($1) $2-$3");
        }
        return digits;
    }

    /** {@code 01310100} → {@code 01310-100}. */
    public static String formatZipCode(String digits) {
        if (digits == null || digits.length() != 8) {
            return digits;
        }
        return digits.substring(0, 5) + "-" + digits.substring(5);
    }

    private static int cpfCheckDigit(String digits, int length) {
        int sum = 0;
        for (int i = 0, weight = length + 1; i < length; i++, weight--) {
            sum += digitAt(digits, i) * weight;
        }
        return mod11(sum);
    }

    private static int cnpjCheckDigit(String digits, int length, int weightOffset) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += digitAt(digits, i) * CNPJ_WEIGHTS[i + weightOffset];
        }
        return mod11(sum);
    }

    private static int mod11(int sum) {
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private static int digitAt(String digits, int index) {
        return digits.charAt(index) - '0';
    }

    private static boolean allSameDigit(String digits) {
        return digits.chars().allMatch(c -> c == digits.charAt(0));
    }
}
