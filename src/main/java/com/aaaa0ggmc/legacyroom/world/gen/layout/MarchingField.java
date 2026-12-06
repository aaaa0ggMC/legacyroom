package com.aaaa0ggmc.legacyroom.world.gen.layout;

import net.minecraft.util.EnumFacing;

/**
 * Full 3D integer-lattice Marching Cubes face-mask evaluator.
 * <p>
 * Every block cube {@code (wx, wy, wz)} evaluates the exact same deterministic 3D scalar field
 * at its 8 integer corner vertices {@code (wx+{0,1}, wy+{0,1}, wz+{0,1})}, packing them into
 * an 8-bit integer {@code cornerBits (0..255)}. Each of the 6 cube faces then extracts its own
 * 4 corner bits into a standard 4-bit Marching Squares mask {@code 0..15}.
 * <p>
 * Because adjacent blocks across all 6 directions (±X, ±Y, ±Z) AND adjacent faces meeting at
 * any of a cube's 12 edges (90° corners, T-junctions, 4-sided pillars, steps, wall-to-baseboard)
 * read the exact same integer lattice vertices, continuity is mathematically guaranteed in full 3D.
 * <p>
 * 8-bit cube corner layout:
 * <ul>
 *   <li>bit 0 (1):   (wx,   wy,   wz  ) Bottom-NW</li>
 *   <li>bit 1 (2):   (wx+1, wy,   wz  ) Bottom-NE</li>
 *   <li>bit 2 (4):   (wx,   wy,   wz+1) Bottom-SW</li>
 *   <li>bit 3 (8):   (wx+1, wy,   wz+1) Bottom-SE</li>
 *   <li>bit 4 (16):  (wx,   wy+1, wz  ) Top-NW</li>
 *   <li>bit 5 (32):  (wx+1, wy+1, wz  ) Top-NE</li>
 *   <li>bit 6 (64):  (wx,   wy+1, wz+1) Top-SW</li>
 *   <li>bit 7 (128): (wx+1, wy+1, wz+1) Top-SE</li>
 * </ul>
 */
public final class MarchingField {

    private MarchingField() {
    }

    /**
     * Evaluates all 8 corner vertices of cube {@code (wx, wy, wz)} against a continuous 3D field.
     */
    public static int cubeCornerBits(long salt, int wx, int wy, int wz, double threshold,
                                     double macroScale, double detailScale, double yScale) {
        int bits = 0;
        if (sample3D(salt, wx, wy, wz, macroScale, detailScale, yScale) > threshold) {
            bits |= 1;
        }
        if (sample3D(salt, wx + 1, wy, wz, macroScale, detailScale, yScale) > threshold) {
            bits |= 2;
        }
        if (sample3D(salt, wx, wy, wz + 1, macroScale, detailScale, yScale) > threshold) {
            bits |= 4;
        }
        if (sample3D(salt, wx + 1, wy, wz + 1, macroScale, detailScale, yScale) > threshold) {
            bits |= 8;
        }
        if (sample3D(salt, wx, wy + 1, wz, macroScale, detailScale, yScale) > threshold) {
            bits |= 16;
        }
        if (sample3D(salt, wx + 1, wy + 1, wz, macroScale, detailScale, yScale) > threshold) {
            bits |= 32;
        }
        if (sample3D(salt, wx, wy + 1, wz + 1, macroScale, detailScale, yScale) > threshold) {
            bits |= 64;
        }
        if (sample3D(salt, wx + 1, wy + 1, wz + 1, macroScale, detailScale, yScale) > threshold) {
            bits |= 128;
        }
        return bits;
    }

    private static double sample3D(long salt, int vx, int vy, int vz,
                                   double macroScale, double detailScale, double yScale) {
        double macro = BackroomsNoiseField.noise3d(salt ^ 0xA17C01L,
                vx * macroScale, vy * (yScale * 0.45), vz * macroScale);
        double detail = BackroomsNoiseField.noise3d(salt ^ 0xA17C02L,
                vx * detailScale, vy * yScale, vz * detailScale);
        double fine = BackroomsNoiseField.noise3d(salt ^ 0xA17C03L,
                vx * (detailScale * 2.0) + 11.3, vy * (yScale * 1.6), vz * (detailScale * 2.0) - 7.1);
        return macro * 0.48 + detail * 0.36 + fine * 0.16;
    }

    /**
     * Extracts the 4-bit Marching Squares mask (0..15) for a specific cube face from the 8 corner bits.
     * Bit order matches UV corners of {@code marching_cube.json}:
     * bit 0 = (u=0, v=0), bit 1 = (u=16, v=0), bit 2 = (u=0, v=16), bit 3 = (u=16, v=16).
     */
    public static int faceMask(int b, EnumFacing side) {
        switch (side) {
            case UP:
                // uv [0,0,16,16]: (0,0)=Top-NW(4), (16,0)=Top-NE(5), (0,16)=Top-SW(6), (16,16)=Top-SE(7)
                return ((b >>> 4) & 1)
                        | (((b >>> 5) & 1) << 1)
                        | (((b >>> 6) & 1) << 2)
                        | (((b >>> 7) & 1) << 3);
            case DOWN:
                // uv [0,16,16,0]: (0,0)=Bot-NW(0), (16,0)=Bot-NE(1), (0,16)=Bot-SW(2), (16,16)=Bot-SE(3)
                return (b & 1)
                        | (((b >>> 1) & 1) << 1)
                        | (((b >>> 2) & 1) << 2)
                        | (((b >>> 3) & 1) << 3);
            case SOUTH:
                // uv [0,0,16,16]: (0,0)=Top-SW(6), (16,0)=Top-SE(7), (0,16)=Bot-SW(2), (16,16)=Bot-SE(3)
                return ((b >>> 6) & 1)
                        | (((b >>> 7) & 1) << 1)
                        | (((b >>> 2) & 1) << 2)
                        | (((b >>> 3) & 1) << 3);
            case NORTH:
                // uv [16,0,0,16]: (0,0)=Top-NW(4), (16,0)=Top-NE(5), (0,16)=Bot-NW(0), (16,16)=Bot-NE(1)
                return ((b >>> 4) & 1)
                        | (((b >>> 5) & 1) << 1)
                        | ((b & 1) << 2)
                        | (((b >>> 1) & 1) << 3);
            case WEST:
                // uv [0,0,16,16]: (0,0)=Top-NW(4), (16,0)=Top-SW(6), (0,16)=Bot-NW(0), (16,16)=Bot-SW(2)
                return ((b >>> 4) & 1)
                        | (((b >>> 6) & 1) << 1)
                        | ((b & 1) << 2)
                        | (((b >>> 2) & 1) << 3);
            case EAST:
                // uv [16,0,0,16]: (0,0)=Top-NE(5), (16,0)=Top-SE(7), (0,16)=Bot-NE(1), (16,16)=Bot-SE(3)
                return ((b >>> 5) & 1)
                        | (((b >>> 7) & 1) << 1)
                        | (((b >>> 1) & 1) << 2)
                        | (((b >>> 3) & 1) << 3);
            default:
                return 0;
        }
    }
}
