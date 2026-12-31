package ua.deadrails;

import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LocomotiveItem extends Item {
    public LocomotiveItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (!world.isClient) {
            BlockPos pos = context.getBlockPos().up();
            LocomotiveEntity loco = new LocomotiveEntity(DeadRailsMod.LOCOMOTIVE, world);
            loco.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            if (!world.isSpaceEmpty(loco)) return ActionResult.FAIL;
            world.spawnEntity(loco);
            context.getStack().decrementUnlessCreative(1, context.getPlayer());
        }
        return ActionResult.SUCCESS;
    }
}
