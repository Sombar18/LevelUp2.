package com.example.levelup.progression;

import com.example.levelup.data.ItemProgress;

/**
 * Curva de experiencia (valores provisionales; pasarán a la configuración).
 * Referencia con 1 XP por acción: nivel 10 ~ 300 acciones,
 * nivel 50 ~ 14.000, nivel 100 ~ 79.000.
 */
public final class LevelCurve {

    private static final double BASE = 2.0;
    private static final double EXPONENT = 1.5;
    private static final long OFFSET = 10L;

    private LevelCurve() {
    }

    /** XP necesaria para pasar de {@code level} a {@code level + 1}. */
    public static long xpToNext(int level) {
        if (level >= ItemProgress.MAX_LEVEL) {
            return 0L;
        }
        return (long) (BASE * Math.pow(level, EXPONENT)) + OFFSET;
    }
}
