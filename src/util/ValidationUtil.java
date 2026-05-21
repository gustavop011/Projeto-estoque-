
package util;
import exception.AppExeption;

import java.math.BigDecimal;

public final class ValidationUtil {
    private ValidationUtil() {}

    public static void required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppExeption("Campo obrigatório: " + field);
        }
    }

    public static void positive(int value, String field) {
        if (value <= 0) throw new AppExeption(field + " deve ser maior que zero.");
    }

    public static void positiveOrZero(int value, String field) {
        if (value < 0) throw new AppExeption(field + " não pode ser negativo.");
    }

    public static void positiveOrZero(BigDecimal value, String field) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new AppExeption(field + " não pode ser negativo.");
        }
    }
}
