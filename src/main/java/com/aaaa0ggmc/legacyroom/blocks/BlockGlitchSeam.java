package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.core.BackroomsTeleporter;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Unstable seam. Walking into it or using it slips the player one level deeper.
 */
public class BlockGlitchSeam extends Block {

    public BlockGlitchSeam(String name) {
        super(Material.PORTAL);
        setSoundType(SoundType.GLASS);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(50.0f);
        setResistance(6000.0f);
        setLightLevel(0.7f);
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (entity instanceof EntityPlayerMP) {
            tryNoclip((EntityPlayerMP) entity);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (player instanceof EntityPlayerMP) {
            tryNoclip((EntityPlayerMP) player);
        }
        return true;
    }

    private static void tryNoclip(EntityPlayerMP player) {
        if (player.world.isRemote || BackroomsTeleporter.isOnNoclipCooldown(player)) {
            return;
        }
        BackroomsTeleporter.setNoclipCooldown(player, 80);
        player.world.playSound(null, player.getPosition(), ModSounds.NOCLIP_WHOOSH, SoundCategory.PLAYERS, 0.8f, 1.0f);
        LevelId here = LevelId.fromDimensionId(player.dimension);
        if (here == null) {
            BackroomsTeleporter.sendToLevel(player, LevelId.LEVEL_0);
        } else {
            BackroomsTeleporter.sendToLevel(player, here.getPrimaryNext());
        }
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + rand.nextDouble();
            double y = pos.getY() + rand.nextDouble();
            double z = pos.getZ() + rand.nextDouble();
            world.spawnParticle(EnumParticleTypes.PORTAL, x, y, z,
                    (rand.nextDouble() - 0.5) * 0.2, (rand.nextDouble() - 0.5) * 0.2, (rand.nextDouble() - 0.5) * 0.2);
        }
    }
}
