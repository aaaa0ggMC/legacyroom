package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.core.BackroomsTeleporter;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemBlankKey extends Item {

    private static final EnumFacing[] NEIGHBORS = EnumFacing.VALUES;

    public ItemBlankKey() {
        setMaxStackSize(16);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (LevelId.isBackrooms(world.provider.getDimension())) {
            return EnumActionResult.FAIL;
        }
        if (!world.getBlockState(pos).getMaterial().isSolid()) {
            return EnumActionResult.FAIL;
        }
        if (countSolidNeighbors(world, pos) < 3) {
            return EnumActionResult.FAIL;
        }
        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (!(player instanceof EntityPlayerMP)) {
            return EnumActionResult.FAIL;
        }
        EntityPlayerMP playerMP = (EntityPlayerMP) player;
        if (!player.capabilities.isCreativeMode) {
            player.getHeldItem(hand).shrink(1);
        }
        world.playSound(null, player.posX, player.posY, player.posZ,
                ModSounds.NOCLIP_WHOOSH, SoundCategory.PLAYERS, 0.85f, 0.7f);
        BackroomsTeleporter.sendToLevel(playerMP, LevelId.LEVEL_0);
        return EnumActionResult.SUCCESS;
    }

    private static int countSolidNeighbors(World world, BlockPos pos) {
        int solid = 0;
        for (EnumFacing face : NEIGHBORS) {
            if (world.getBlockState(pos.offset(face)).getMaterial().isSolid()) {
                solid++;
            }
        }
        return solid;
    }
}
