package com.tinysize;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Guarda el factor de escala de cada jugador (lo comparten cliente y servidor). */
public final class ScaleManager {
    /** El jugador mide 1.8 bloques = 28.8 pixeles (1 bloque = 16 pixeles). */
    public static final float PLAYER_HEIGHT_PIXELS = 28.8F;

    private static final Map<UUID, Float> SCALES = new ConcurrentHashMap<>();

    private ScaleManager() {}

    public static float get(UUID id) {
        return SCALES.getOrDefault(id, 1.0F);
    }

    public static void set(UUID id, float scale) {
        if (Math.abs(scale - 1.0F) < 0.0001F) {
            SCALES.remove(id);
        } else {
            SCALES.put(id, scale);
        }
    }

    public static void remove(UUID id) {
        SCALES.remove(id);
    }

    public static float pixelsToScale(int pixels) {
        return pixels / PLAYER_HEIGHT_PIXELS;
    }
}
