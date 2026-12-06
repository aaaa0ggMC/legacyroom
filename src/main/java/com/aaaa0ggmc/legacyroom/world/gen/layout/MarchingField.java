package com.aaaa0ggmc.legacyroom.world.gen.layout;

/**
 * Vertex-shared Marching Squares mask evaluator for seamless multi-block surface variation.
 * <p>
 * Every mask bit is computed strictly from integer grid vertex coordinates shared by neighbouring blocks,
 * guaranteeing 100% continuous seams across block and chunk boundaries with zero runtime neighbour lookup cost.
 * <p>
 * Bit layout (matches model UV coordinates):
 * <ul>
 *   <li>Floor / Ceiling (XZ plane): bit 0 = NW (wx, wz), bit 1 = NE (wx+1, wz), bit 2 = SW (wx, wz+1), bit 3 = SE (wx+1, wz+1)</li>
 *   <li>Wall (along X or Z, vertical Y): bit 0 = Top-Left (u, y+1), bit 1 = Top-Right (u+1, y+1), bit 2 = Bot-Left (u, y), bit 3 = Bot-Right (u+1, y)</li>
 * </ul>
 */
public final class MarchingField {

    private MarchingField() {
    }

    /**
     * Evaluates a 4-bit horizontal Marching Squares mask (0..15) for floor puddles, carpet stains,
     * concrete dampness, or ceiling leak rings.
     *
     * @param seed       story/dimension seed
     * @param wx         world block X
     * @param wz         world block Z
     * @param threshold  activation threshold in (0, 1); lower values produce larger, more connected stains
     * @param macroScale low-frequency patch envelope frequency (e.g. 0.032)
     * @param detailScale high-frequency organic shoreline frequency (e.g. 0.16)
     */
    public static int horizontalMask(long seed, int wx, int wz, double threshold,
                                     double macroScale, double detailScale) {
        int mask = 0;
        if (sampleHorizontal(seed, wx, wz, macroScale, detailScale) > threshold) {
            mask |= 1; // NW (u=0, v=0)
        }
        if (sampleHorizontal(seed, wx + 1, wz, macroScale, detailScale) > threshold) {
            mask |= 2; // NE (u=1, v=0)
        }
        if (sampleHorizontal(seed, wx, wz + 1, macroScale, detailScale) > threshold) {
            mask |= 4; // SW (u=0, v=1)
        }
        if (sampleHorizontal(seed, wx + 1, wz + 1, macroScale, detailScale) > threshold) {
            mask |= 8; // SE (u=1, v=1)
        }
        return mask;
    }

    private static double sampleHorizontal(long seed, int vx, int vz, double macroScale, double detailScale) {
        double macro = BackroomsNoiseField.warpedFbm2d(seed ^ 0xA17C01L, vx, vz, macroScale, 0.45);
        double detail = BackroomsNoiseField.warpedFbm2d(seed ^ 0xA17C02L, vx, vz, detailScale, 0.30);
        return macro * 0.56 + detail * 0.44;
    }

    /**
     * Evaluates a 4-bit vertical wall Marching Squares mask (0..15) for multi-block torn/peeling wallpaper
     * or water-damaged plaster. Adjacent blocks along the same wall plane and across vertical layers share
     * exact integer vertices, producing natural ragged tears spanning multiple blocks.
     *
     * @param seed      story/dimension seed
     * @param wx        world block X
     * @param wy        world block Y
     * @param wz        world block Z
     * @param alongZ    true when the wall runs along the Z axis (exposed faces West/East), false along X (North/South)
     * @param floorY    story floor Y (used for subtle rising-damp peel bias near bottom/top)
     * @param ceilY     story ceiling Y
     * @param threshold activation threshold in (0, 1)
     */
    public static int wallMask(long seed, int wx, int wy, int wz, boolean alongZ,
                               int floorY, int ceilY, double threshold) {
        int dx = alongZ ? 0 : 1;
        int dz = alongZ ? 1 : 0;
        int mask = 0;
        if (sampleWall(seed, wx, wy + 1, wz, floorY, ceilY) > threshold) {
            mask |= 1; // Top-Left  (u=0, v=0)
        }
        if (sampleWall(seed, wx + dx, wy + 1, wz + dz, floorY, ceilY) > threshold) {
            mask |= 2; // Top-Right (u=1, v=0)
        }
        if (sampleWall(seed, wx, wy, wz, floorY, ceilY) > threshold) {
            mask |= 4; // Bot-Left  (u=0, v=1)
        }
        if (sampleWall(seed, wx + dx, wy, wz + dz, floorY, ceilY) > threshold) {
            mask |= 8; // Bot-Right (u=1, v=1)
        }
        return mask;
    }

    private static double sampleWall(long seed, int vx, int vy, int vz, int floorY, int ceilY) {
        double macro = BackroomsNoiseField.warpedFbm2d(seed ^ 0x51A101L, vx, vz, 0.030, 0.42);
        double tear = BackroomsNoiseField.noise3d(seed ^ 0x51A102L, vx * 0.24, vy * 0.30, vz * 0.24);
        double fine = BackroomsNoiseField.noise3d(seed ^ 0x51A103L, vx * 0.48 + 11.3, vy * 0.52, vz * 0.48 - 7.1);
        double val = macro * 0.46 + tear * 0.38 + fine * 0.16;
        // Slight humidity bias near damp floor skirting and near leaking ceiling edge
        if (vy <= floorY + 2) {
            val += 0.045;
        } else if (vy >= ceilY - 1) {
            val += 0.035;
        }
        return val;
    }
}
