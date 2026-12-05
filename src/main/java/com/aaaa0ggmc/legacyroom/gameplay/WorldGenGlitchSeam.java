package com.aaaa0ggmc.legacyroom.gameplay;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.Random;

/**
 * Rare 1x2 glitch seams on underground overworld stone walls.
 * Call {@link #register()} from mod init.
 */
public final class WorldGenGlitchSeam implements IWorldGenerator {

    private static final EnumFacing[] HORIZONTAL = {
            EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST
    };

    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        GameRegistry.registerWorldGenerator(new WorldGenGlitchSeam(), 120);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0 || !LegacyRoomConfig.gameplay.generateOverworldSeams) {
            return;
        }
        if (ModBlocks.GLITCH_SEAM == null || random.nextInt(40) != 0) {
            return;
        }
        int x = (chunkX << 4) + 2 + random.nextInt(12);
        int z = (chunkZ << 4) + 2 + random.nextInt(12);
        int y = 14 + random.nextInt(37);
        BlockPos origin = new BlockPos(x, y, z);
        BlockPos wall = findStoneWall(world, origin);
        if (wall == null) {
            return;
        }
        IBlockState seam = ModBlocks.GLITCH_SEAM.getDefaultState();
        world.setBlockState(wall, seam, 2);
        if (world.getBlockState(wall.up()).getBlock() == Blocks.STONE) {
            world.setBlockState(wall.up(), seam, 2);
        }
        scatterDressing(world, random, wall);
    }

    private static BlockPos findStoneWall(World world, BlockPos origin) {
        for (int dy = 0; dy <= 8; dy++) {
            BlockPos pos = origin.up(dy);
            if (!isStone(world, pos) || !world.isAirBlock(pos.up())) {
                continue;
            }
            for (EnumFacing face : HORIZONTAL) {
                if (world.isAirBlock(pos.offset(face))) {
                    return pos;
                }
            }
        }
        return null;
    }

    private static boolean isStone(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.getBlock() == Blocks.STONE && state.getMaterial() == Material.ROCK;
    }

    private static void scatterDressing(World world, Random random, BlockPos wall) {
        int pieces = 2 + random.nextInt(2);
        for (int i = 0; i < pieces; i++) {
            EnumFacing face = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
            BlockPos spot = wall.offset(face).down(random.nextInt(2));
            if (!world.isAirBlock(spot) && world.getBlockState(spot).getBlock() != Blocks.STONE) {
                continue;
            }
            if (random.nextBoolean() && ModBlocks.DAMP_CARPET != null) {
                world.setBlockState(spot, ModBlocks.DAMP_CARPET.getDefaultState(), 2);
            } else if (ModBlocks.YELLOW_WALLPAPER != null) {
                world.setBlockState(spot, ModBlocks.YELLOW_WALLPAPER.getDefaultState(), 2);
            }
        }
    }
}
