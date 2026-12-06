package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.core.BackroomsTeleporter;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Threshold. Mode 0 continues, mode 1 branches, mode 2 returns.
 */
public class BlockThresholdDoor extends Block {

    public static final PropertyInteger MODE = PropertyInteger.create("mode", 0, 2);

    public BlockThresholdDoor(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(50.0f);
        setResistance(6000.0f);
        setLightLevel(0.55f);
        setDefaultState(blockState.getBaseState().withProperty(MODE, 0));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!(player instanceof EntityPlayerMP) || world.isRemote) {
            return true;
        }
        EntityPlayerMP mp = (EntityPlayerMP) player;
        if (BackroomsTeleporter.isOnNoclipCooldown(mp)) {
            return true;
        }
        BackroomsTeleporter.setNoclipCooldown(mp, 60);
        world.playSound(null, pos, ModSounds.NOCLIP_WHOOSH, SoundCategory.BLOCKS, 0.8f, 1.0f);
        LevelId here = LevelId.fromDimensionId(mp.dimension);
        if (here == null) {
            BackroomsTeleporter.sendToLevel(mp, LevelId.LEVEL_0);
            return true;
        }
        int mode = state.getValue(MODE);
        if (mode == 1) {
            BackroomsTeleporter.sendToLevel(mp, here.getAlternateNext());
        } else if (mode == 2) {
            BackroomsTeleporter.returnToOverworld(mp);
        } else {
            BackroomsTeleporter.sendToLevel(mp, here.getPrimaryNext());
        }
        return true;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
                                            float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        int mode = Math.max(0, Math.min(2, meta));
        return getDefaultState().withProperty(MODE, mode);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(MODE, Math.max(0, Math.min(2, meta)));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(MODE);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, MODE);
    }

    private static final net.minecraft.util.math.AxisAlignedBB DOOR_BOX =
            new net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 5.0D / 16.0D, 1.0D, 1.0D, 11.0D / 16.0D);

    @Override
    public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess source, BlockPos pos) {
        return DOOR_BOX;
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
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT;
    }
}
