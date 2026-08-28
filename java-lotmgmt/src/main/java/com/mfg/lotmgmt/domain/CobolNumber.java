package com.mfg.lotmgmt.domain;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Conversion helpers for COBOL DISPLAY (zoned decimal) numeric fields with an implied
 * decimal point, optionally carrying a trailing overpunch sign as used by {@code S9(n)V9(m)}
 * pictures.
 */
public final class CobolNumber {

    private static final String POSITIVE_OVERPUNCH = "{ABCDEFGHI";
    private static final String NEGATIVE_OVERPUNCH = "}JKLMNOPQR";

    private CobolNumber() {
    }

    /** Parses a zoned decimal field, applying {@code scale} digits of implied decimal point. */
    public static BigDecimal parse(String field, int scale) {
        String digits = field.trim();
        if (digits.isEmpty()) {
            return BigDecimal.ZERO.setScale(scale);
        }
        boolean negative = false;
        char last = digits.charAt(digits.length() - 1);
        int overpunch = NEGATIVE_OVERPUNCH.indexOf(last);
        if (overpunch >= 0) {
            negative = true;
            digits = digits.substring(0, digits.length() - 1) + overpunch;
        } else {
            overpunch = POSITIVE_OVERPUNCH.indexOf(last);
            if (overpunch >= 0) {
                digits = digits.substring(0, digits.length() - 1) + overpunch;
            }
        }
        if (digits.startsWith("+") || digits.startsWith("-")) {
            negative = digits.charAt(0) == '-';
            digits = digits.substring(1);
        }
        BigDecimal value = new BigDecimal(new BigInteger(digits), scale);
        return negative ? value.negate() : value;
    }

    public static int parseInt(String field) {
        String digits = field.trim();
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    /**
     * Renders a value back into a zoned decimal field of {@code width} digits. Negative values
     * of signed fields are written with a trailing overpunch sign, mirroring the input format.
     */
    public static String format(BigDecimal value, int width, int scale) {
        BigDecimal scaled = value.setScale(scale, java.math.RoundingMode.HALF_UP);
        boolean negative = scaled.signum() < 0;
        String digits = scaled.abs().unscaledValue().toString();
        if (digits.length() > width) {
            digits = digits.substring(digits.length() - width);
        }
        digits = "0".repeat(width - digits.length()) + digits;
        if (negative) {
            int lastDigit = digits.charAt(width - 1) - '0';
            digits = digits.substring(0, width - 1) + NEGATIVE_OVERPUNCH.charAt(lastDigit);
        }
        return digits;
    }

    public static String formatInt(int value, int width) {
        String digits = Integer.toString(Math.abs(value));
        if (digits.length() > width) {
            digits = digits.substring(digits.length() - width);
        }
        return "0".repeat(width - digits.length()) + digits;
    }
}
