package com.aaaa0ggmc.legacyroom.core;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;

public final class BackroomsTeleporter implements ITeleporter {

    private static final String TAG_ROOT = LegacyRoomMod.MODID + "_return";
    private static final String TAG_X = "x";
    private static final String TAG_Y = "y";
    private static final String TAG_Z = "z";
    private static final String TAG_DIM = "dim";
    private static final String TAG_COOLDOWN = LegacyRoomMod.MODID + "_noclip_cd";

    private final BlockPos requestedPos;
    private final LevelId targetLevel;

    private BackroomsTeleporter(BlockPos requestedPos, LevelId targetLevel) {
        this.requestedPos = requestedPos;
        this.targetLevel = targetLevel;
    }

    public static void saveReturnPointIfOverworld(EntityPlayerMP player) {
        if (LevelId.isBackrooms(player.dimension)) {
            return;
        }
        NBTTagCompound persisted = getPersisted(player);
        NBTTagCompound ret = new NBTTagCompound();
        ret.setDouble(TAG_X, player.posX);
        ret.setDouble(TAG_Y, player.posY);
        ret.setDouble(TAG_Z, player.posZ);
        ret.setInteger(TAG_DIM, player.dimension);
        persisted.setTag(TAG_ROOT, ret);
    }

    public static boolean isOnNoclipCooldown(EntityPlayer player) {
        NBTTagCompound persisted = getPersisted(player);
        long until = persisted.getLong(TAG_COOLDOWN);
        return player.world.getTotalWorldTime() < until;
    }

    public static void setNoclipCooldown(EntityPlayer player, int ticks) {
        NBTTagCompound persisted = getPersisted(player);
        persisted.setLong(TAG_COOLDOWN, player.world.getTotalWorldTime() + ticks);
    }

    public static boolean sendToLevel(EntityPlayerMP player, LevelId target) {
        if (player == null || target == null || player.world.isRemote) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        int targetDim = target.getDimensionId();
        if (player.dimension == targetDim) {
            return false;
        }
        saveReturnPointIfOverworld(player);
        WorldServer dest = server.getWorld(targetDim);
        if (dest == null) {
            return false;
        }
        int spawnX = ((int) Math.floor(player.posX) & ~15) + 8;
        int spawnZ = ((int) Math.floor(player.posZ) & ~15) + 8;
        BlockPos req = new BlockPos(spawnX, target.getDefaultSpawnY(), spawnZ);
        player.fallDistance = 0.0F;
        player.changeDimension(targetDim, new BackroomsTeleporter(req, target));
        return true;
    }

    public static boolean returnToOverworld(EntityPlayerMP player) {
        if (player == null || player.world.isRemote) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        NBTTagCompound persisted = getPersisted(player);
        int destDim = 0;
        BlockPos destPos;
        if (persisted.hasKey(TAG_ROOT)) {
            NBTTagCompound ret = persisted.getCompoundTag(TAG_ROOT);
            destDim = ret.getInteger(TAG_DIM);
            if (LevelId.isBackrooms(destDim)) {
                destDim = 0;
            }
            destPos = new BlockPos(ret.getDouble(TAG_X), Math.max(4.0, ret.getDouble(TAG_Y)), ret.getDouble(TAG_Z));
        } else {
            WorldServer ow = server.getWorld(0);
            destPos = ow.getTopSolidOrLiquidBlock(ow.getSpawnPoint());
        }
        if (player.dimension == destDim) {
            player.setPositionAndUpdate(destPos.getX() + 0.5, destPos.getY() + 0.1, destPos.getZ() + 0.5);
            return true;
        }
        player.fallDistance = 0.0F;
        player.changeDimension(destDim, new BackroomsTeleporter(destPos, null));
        return true;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        BlockPos safe = findSafeSpot(world, requestedPos, targetLevel);
        entity.motionX = 0.0;
        entity.motionY = 0.0;
        entity.motionZ = 0.0;
        entity.fallDistance = 0.0F;
        entity.setLocationAndAngles(safe.getX() + 0.5, safe.getY() + 0.1, safe.getZ() + 0.5, yaw, entity.rotationPitch);
        if (entity instanceof EntityPlayerMP) {
            ((EntityPlayerMP) entity).connection.setPlayerLocation(
                    safe.getX() + 0.5, safe.getY() + 0.1, safe.getZ() + 0.5, yaw, entity.rotationPitch);
        }
    }

    private static BlockPos findSafeSpot(World world, BlockPos origin, LevelId level) {
        // Ensure chunk is generated before scanning.
        world.getChunk(origin);
        int baseY = Math.max(5, Math.min(world.getActualHeight() - 5, origin.getY()));
        if (level == LevelId.LEVEL_94 || level == LevelId.LEVEL_11 || level == null) {
            BlockPos surface = world.getTopSolidOrLiquidBlock(new BlockPos(origin.getX(), baseY, origin.getZ()));
            if (isStandable(world, surface)) {
                return surface;
            }
        }
        for (int radius = 0; radius <= 8; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    for (int dy = 0; dy <= 6; dy++) {
                        BlockPos up = new BlockPos(origin.getX() + dx, baseY + dy, origin.getZ() + dz);
                        if (isStandable(world, up)) {
                            return up;
                        }
                        if (dy > 0) {
                            BlockPos down = new BlockPos(origin.getX() + dx, baseY - dy, origin.getZ() + dz);
                            if (down.getY() > 4 && isStandable(world, down)) {
                                return down;
                            }
                        }
                    }
                }
            }
        }
        // Fallback: carve a safe 2-high pocket with floor.
        BlockPos fallback = new BlockPos(origin.getX(), baseY, origin.getZ());
        world.setBlockToAir(fallback);
        world.setBlockToAir(fallback.up());
        if (world.isAirBlock(fallback.down())) {
            world.setBlockState(fallback.down(), Blocks.STONE.getDefaultState());
        }
        return fallback;
    }

    private static boolean isStandable(World world, BlockPos pos) {
        if (pos.getY() < 4 || pos.getY() >= world.getActualHeight() - 3) {
            return false;
        }
        IBlockState floor = world.getBlockState(pos.down());
        IBlockState feet = world.getBlockState(pos);
        IBlockState head = world.getBlockState(pos.up());
        boolean solidFloor = floor.getMaterial().isSolid();
        boolean clearFeet = !feet.getMaterial().blocksMovement() && !feet.getMaterial().isLiquid();
        boolean clearHead = !head.getMaterial().blocksMovement() && !head.getMaterial().isLiquid();
        return solidFloor && clearFeet && clearHead;
    }

    private static NBTTagCompound getPersisted(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        }
        return persisted;
    }
}
