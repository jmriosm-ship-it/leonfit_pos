package com.pos.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Las formas de vender un producto: por unidad (un pote, una barra), por gramo o por libra.
 * La cantidad puede tener decimales en gramos y libras (0,5 lb), pero no en unidades.
 */
public final class Unidad {

    public static final String UND = "UND";
    public static final String GRAMO = "G";
    public static final String LIBRA = "LB";

    public static final List<String> TODAS = List.of(UND, GRAMO, LIBRA);

    private Unidad() {
    }

    // Texto para elegir en pantalla: Unidad, Gramo o Libra.
    public static String nombre(String u) {
        return switch (u == null ? UND : u) {
            case GRAMO -> "Gramo";
            case LIBRA -> "Libra";
            default -> "Unidad";
        };
    }

    // Abreviatura que va junto a la cantidad: und, g, lb.
    public static String corta(String u) {
        return switch (u == null ? UND : u) {
            case GRAMO -> "g";
            case LIBRA -> "lb";
            default -> "";
        };
    }

    // Cuántos decimales admite la cantidad en esa unidad (las unidades enteras no admiten decimales).
    public static int decimales(String u) {
        return u == null || UND.equals(u) ? 0 : 3;
    }

    // De cuánto en cuánto suben y bajan los botones + y − del carrito: 1 und, 50 g o 0,5 lb.
    public static BigDecimal paso(String u) {
        return switch (u == null ? UND : u) {
            case GRAMO -> new BigDecimal("50");
            case LIBRA -> new BigDecimal("0.5");
            default -> BigDecimal.ONE;
        };
    }

    // 2 -> "2 und", 0.5 -> "0,5 lb", 250 -> "250 g" (sin ceros de sobra).
    public static String formatear(BigDecimal cantidad, String u) {
        return (numero(cantidad) + " " + corta(u)).trim();
    }

    // El número solo, sin ceros de sobra: 2.500 -> "2,5"; 3.000 -> "3".
    public static String numero(BigDecimal cantidad) {
        if (cantidad == null) {
            return "0";
        }
        BigDecimal limpio = cantidad.stripTrailingZeros();
        if (limpio.scale() < 0) {
            limpio = limpio.setScale(0, RoundingMode.UNNECESSARY);
        }
        return limpio.toPlainString().replace('.', ',');
    }

    // Lee lo que escribió el cajero ("0,5", "1.5", "250"). Devuelve null si no es un número.
    public static BigDecimal leer(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
