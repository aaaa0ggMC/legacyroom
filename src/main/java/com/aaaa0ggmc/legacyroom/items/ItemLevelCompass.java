package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class ItemLevelCompass extends Item {

    public ItemLevelCompass() {
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (world.isRemote) {
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
        if (player.getCooldownTracker().hasCooldown(this)) {
            return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
        }
        player.getCooldownTracker().setCooldown(this, 40);
        if (!LevelId.isBackrooms(world.provider.getDimension())) {
            player.sendStatusMessage(new TextComponentString("--"), true);
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
        BlockPos found = scanNearest(world, player);
        if (found == null) {
            player.sendStatusMessage(new TextComponentString("--"), true);
        } else {
            double dx = (found.getX() + 0.5) - player.posX;
            double dz = (found.getZ() + 0.5) - player.posZ;
            int meters = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
            player.sendStatusMessage(new TextComponentString(bearing(dx, dz) + " ~" + meters + "m"), true);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    private static BlockPos scanNearest(World world, EntityPlayer player) {
        BlockPos origin = player.getPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        int minY = Math.max(1, origin.getY() - 10);
        int maxY = Math.min(world.getActualHeight() - 1, origin.getY() + 10);
        for (int dx = -64; dx <= 64; dx++) {
            for (int dz = -64; dz <= 64; dz++) {
                double horiz = dx * (double) dx + dz * (double) dz;
                if (horiz > 64.0 * 64.0 || horiz >= bestDist * bestDist) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    if (!world.isBlockLoaded(pos)) {
                        continue;
                    }
                    Block block = world.getBlockState(pos).getBlock();
                    if (block == ModBlocks.THRESHOLD_DOOR || block == ModBlocks.GLITCH_SEAM) {
                        double dist = Math.sqrt(horiz + (y - origin.getY()) * (double) (y - origin.getY()));
                        if (dist < bestDist) {
                            bestDist = dist;
                            best = pos;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static String bearing(double dx, double dz) {
        // Minecraft yaw 0 faces +Z (south). Compass letters follow world axes: +X east, +Z south.
        if (Math.abs(dx) < 1.5 && Math.abs(dz) < 1.5) {
            return "HERE";
        }
        String ns = dz > 0.5 ? "S" : (dz < -0.5 ? "N" : "");
        String ew = dx > 0.5 ? "E" : (dx < -0.5 ? "W" : "");
        String dir = ns + ew;
        return dir.isEmpty() ? "--" : dir;
    }
}
