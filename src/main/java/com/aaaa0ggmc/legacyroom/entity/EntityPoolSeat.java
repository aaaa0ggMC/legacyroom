package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * Lightweight invisible seat entity supporting both sitting (office chairs, pool benches)
 * and true reclining (2-block poolside loungers). Auto-despawns when dismounted or when
 * the host furniture block is removed.
 */
public class EntityPoolSeat extends Entity {

    private static final DataParameter<Boolean> RECLINING =
            EntityDataManager.createKey(EntityPoolSeat.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Float> SEAT_YAW =
            EntityDataManager.createKey(EntityPoolSeat.class, DataSerializers.FLOAT);

    private BlockPos hostPos;
    private int idleTicks = 0;

    public EntityPoolSeat(World world) {
        super(world);
        this.noClip = true;
        this.setInvisible(true);
        this.setSize(0.01F, 0.01F);
        this.isImmuneToFire = true;
        this.setEntityInvulnerable(true);
    }

    public EntityPoolSeat(World world, BlockPos hostPos, double x, double y, double z, float yaw, boolean reclining) {
        this(world);
        this.hostPos = hostPos;
        this.setPosition(x, y, z);
        this.rotationYaw = yaw;
        this.dataManager.set(RECLINING, reclining);
        this.dataManager.set(SEAT_YAW, yaw);
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(RECLINING, false);
        this.dataManager.register(SEAT_YAW, 0.0F);
    }

    public boolean isReclining() {
        return this.dataManager.get(RECLINING);
    }

    public float getSeatYaw() {
        return this.dataManager.get(SEAT_YAW);
    }

    @Override
    public double getMountedYOffset() {
        return isReclining() ? -0.18D : 0.0D;
    }

    @Override
    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote) {
            return;
        }
        if (this.hostPos == null) {
            this.hostPos = new BlockPos(this.posX, this.posY, this.posZ);
        }
        Block host = this.world.getBlockState(this.hostPos).getBlock();
        boolean validHost = host instanceof BlockPoolLounger
                || host == ModBlocks.POOL_STEP_BENCH
                || host == ModBlocks.OFFICE_CHAIR;
        if (!validHost) {
            this.removePassengers();
            this.setDead();
            return;
        }
        if (!this.isBeingRidden()) {
            this.idleTicks++;
            if (this.idleTicks > 2) {
                this.setDead();
            }
        } else {
            this.idleTicks = 0;
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasKey("HostX")) {
            this.hostPos = new BlockPos(
                    compound.getInteger("HostX"),
                    compound.getInteger("HostY"),
                    compound.getInteger("HostZ"));
        }
        this.dataManager.set(RECLINING, compound.getBoolean("Reclining"));
        this.dataManager.set(SEAT_YAW, compound.getFloat("SeatYaw"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        if (this.hostPos != null) {
            compound.setInteger("HostX", this.hostPos.getX());
            compound.setInteger("HostY", this.hostPos.getY());
            compound.setInteger("HostZ", this.hostPos.getZ());
        }
        compound.setBoolean("Reclining", isReclining());
        compound.setFloat("SeatYaw", getSeatYaw());
    }

    /**
     * Mounts {@code player} onto a seat anchored at {@code hostPos}. Server-safe.
     */
    public static boolean sit(World world, BlockPos hostPos, EntityPlayer player,
                              double x, double y, double z, float yaw, boolean reclining) {
        if (world.isRemote || player.isSneaking()) {
            return true;
        }
        AxisAlignedBB box = new AxisAlignedBB(x - 0.35, y - 0.35, z - 0.35, x + 0.35, y + 0.35, z + 0.35);
        List<EntityPoolSeat> existing = world.getEntitiesWithinAABB(EntityPoolSeat.class, box);
        for (EntityPoolSeat seat : existing) {
            if (seat.isBeingRidden()) {
                return true; // Seat already occupied
            }
            seat.setDead();
        }
        EntityPoolSeat seat = new EntityPoolSeat(world, hostPos, x, y, z, yaw, reclining);
        world.spawnEntity(seat);
        player.rotationYaw = yaw;
        player.startRiding(seat);
        return true;
    }
}
