package com.aaaa0ggmc.legacyroom.core;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import javax.annotation.Nullable;

public enum LevelId {
    LEVEL_0("level_0", "level_0_lobby", 65, false, 0.78f, 0.74f, 0.39f, 0.042f, 0.12f),
    LEVEL_1("level_1", "level_1_habitable", 65, false, 0.42f, 0.45f, 0.49f, 0.036f, 0.08f),
    LEVEL_2("level_2", "level_2_pipes", 65, false, 0.23f, 0.11f, 0.09f, 0.068f, 0.04f),
    LEVEL_37("level_37", "level_37_poolrooms", 66, true, 0.65f, 0.87f, 0.88f, 0.024f, 0.20f),
    LEVEL_4("level_4", "level_4_office", 65, false, 0.60f, 0.64f, 0.67f, 0.028f, 0.14f),
    LEVEL_5("level_5", "level_5_hotel", 65, false, 0.29f, 0.15f, 0.11f, 0.046f, 0.07f),
    LEVEL_94("level_94", "level_94_motion", 72, true, 0.62f, 0.85f, 1.00f, 0.015f, 0.18f),
    LEVEL_11("level_11", "level_11_neon_city", 66, true, 0.08f, 0.05f, 0.16f, 0.018f, 0.09f);

    private final String key;
    private final String dimName;
    private final int defaultSpawnY;
    private final boolean hasSky;
    private final float fogR;
    private final float fogG;
    private final float fogB;
    private final float fogDensity;
    private final float ambientFloor;

    LevelId(String key, String dimName, int defaultSpawnY, boolean hasSky,
            float fogR, float fogG, float fogB, float fogDensity, float ambientFloor) {
        this.key = key;
        this.dimName = dimName;
        this.defaultSpawnY = defaultSpawnY;
        this.hasSky = hasSky;
        this.fogR = fogR;
        this.fogG = fogG;
        this.fogB = fogB;
        this.fogDensity = fogDensity;
        this.ambientFloor = ambientFloor;
    }

    public String getKey() {
        return key;
    }

    public String getDimName() {
        return dimName;
    }

    public int getDefaultSpawnY() {
        return defaultSpawnY;
    }

    public boolean hasSky() {
        return hasSky;
    }

    public float getFogR() {
        return fogR;
    }

    public float getFogG() {
        return fogG;
    }

    public float getFogB() {
        return fogB;
    }

    public float getFogDensity() {
        return fogDensity;
    }

    public float getAmbientFloor() {
        return ambientFloor;
    }

    public int getDimensionId() {
        switch (this) {
            case LEVEL_0: return LegacyRoomConfig.dimensions.level0Lobby;
            case LEVEL_1: return LegacyRoomConfig.dimensions.level1Habitable;
            case LEVEL_2: return LegacyRoomConfig.dimensions.level2Pipes;
            case LEVEL_37: return LegacyRoomConfig.dimensions.level37Poolrooms;
            case LEVEL_4: return LegacyRoomConfig.dimensions.level4Office;
            case LEVEL_5: return LegacyRoomConfig.dimensions.level5Hotel;
            case LEVEL_94: return LegacyRoomConfig.dimensions.level94Motion;
            case LEVEL_11: return LegacyRoomConfig.dimensions.level11NeonCity;
            default: return LegacyRoomConfig.dimensions.level0Lobby;
        }
    }

    /**
     * Primary next level in the exploration progression graph.
     */
    public LevelId getPrimaryNext() {
        switch (this) {
            case LEVEL_0: return LEVEL_1;
            case LEVEL_1: return LEVEL_2;
            case LEVEL_2: return LEVEL_37;
            case LEVEL_37: return LEVEL_4;
            case LEVEL_4: return LEVEL_5;
            case LEVEL_5: return LEVEL_94;
            case LEVEL_94: return LEVEL_11;
            case LEVEL_11: return LEVEL_0;
            default: return LEVEL_0;
        }
    }

    /**
     * Secondary / alternate branch level for branching threshold doors.
     */
    public LevelId getAlternateNext() {
        switch (this) {
            case LEVEL_0: return LEVEL_2;
            case LEVEL_1: return LEVEL_4;
            case LEVEL_2: return LEVEL_5;
            case LEVEL_37: return LEVEL_94;
            case LEVEL_4: return LEVEL_11;
            case LEVEL_5: return LEVEL_37;
            case LEVEL_94: return LEVEL_37;
            case LEVEL_11: return LEVEL_4;
            default: return LEVEL_1;
        }
    }

    @Nullable
    public static LevelId fromDimensionId(int dimId) {
        for (LevelId lvl : values()) {
            if (lvl.getDimensionId() == dimId) {
                return lvl;
            }
        }
        return null;
    }

    @Nullable
    public static LevelId fromKey(String raw) {
        if (raw == null) {
            return null;
        }
        String norm = raw.trim().toLowerCase();
        for (LevelId lvl : values()) {
            if (lvl.key.equals(norm) || lvl.dimName.equals(norm) || lvl.name().toLowerCase().equals(norm)) {
                return lvl;
            }
        }
        if ("0".equals(norm)) return LEVEL_0;
        if ("1".equals(norm)) return LEVEL_1;
        if ("2".equals(norm)) return LEVEL_2;
        if ("37".equals(norm) || "poolrooms".equals(norm) || "pool".equals(norm)) return LEVEL_37;
        if ("4".equals(norm) || "office".equals(norm)) return LEVEL_4;
        if ("5".equals(norm) || "hotel".equals(norm)) return LEVEL_5;
        if ("94".equals(norm) || "motion".equals(norm)) return LEVEL_94;
        if ("11".equals(norm) || "city".equals(norm) || "neon".equals(norm)) return LEVEL_11;
        return null;
    }

    public static boolean isBackrooms(int dimId) {
        return fromDimensionId(dimId) != null;
    }
}
