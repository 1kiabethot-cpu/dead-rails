package ua.deadrails;

import java.util.UUID;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.world.World;

public class CargoWagonEntity extends Entity {
    private final SimpleInventory inventory = new SimpleInventory(27);
    private UUID locomotive;

    public CargoWagonEntity(EntityType<?> type, World world) { super(type, world); }

    public void link(LocomotiveEntity loco) {
        locomotive = loco.getUuid();
        setPosition(loco.getX() + 3.5, loco.getY(), loco.getZ());
    }

    public boolean isLinkedTo(LocomotiveEntity loco) { return loco.getUuid().equals(locomotive); }

    @Override protected void initDataTracker(DataTracker.Builder builder) {}
    @Override public boolean canHit() { return !isRemoved(); }
    @Override public boolean isCollidable() { return true; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld world && locomotive != null
                && world.getEntity(locomotive) instanceof LocomotiveEntity loco) {
            setPosition(loco.getX() + 3.5, loco.getY(), loco.getZ());
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!getWorld().isClient) {
            player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, inventory),
                getDisplayName()));
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (isRemoved() || !(source.getAttacker() instanceof PlayerEntity p) || !p.isSneaking()) return false;
        ItemScatterer.spawn(world, this, inventory);
        dropStack(world, new ItemStack(DeadRailsMod.CARGO_WAGON_ITEM));
        discard();
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid("Locomotive")) locomotive = nbt.getUuid("Locomotive");
        Inventories.readNbt(nbt, inventory.getHeldStacks(), getRegistryManager());
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (locomotive != null) nbt.putUuid("Locomotive", locomotive);
        Inventories.writeNbt(nbt, inventory.getHeldStacks(), getRegistryManager());
    }
}
