package ua.deadrails;

import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LocomotiveEntity extends Entity {
    private static final int MAX_FUEL = 20 * 60 * 30;
    private int fuel;      // тики тяги
    private double speed;  // блоків за тик; плюс = вперед (на захід)

    public LocomotiveEntity(EntityType<?> type, World world) { super(type, world); }

    @Override protected void initDataTracker(DataTracker.Builder builder) {}
    @Override public boolean canHit() { return !isRemoved(); }
    @Override public boolean isCollidable() { return true; }
    @Override public float getStepHeight() { return 1.0F; }

    private static int fuelValue(ItemStack s) {
        if (s.isOf(Items.COAL) || s.isOf(Items.CHARCOAL)) return 20 * 60;
        if (s.isOf(DeadRailsMod.COAL_BRIQUETTE) || s.isOf(Items.COAL_BLOCK)) return 20 * 540;
        if (s.isIn(ItemTags.PLANKS)) return 20 * 10;
        return 0;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (getWorld().isClient) return ActionResult.SUCCESS;
        ItemStack stack = player.getStackInHand(hand);
        int value = fuelValue(stack);
        if (value > 0) {
            if (fuel + value > MAX_FUEL) {
                player.sendMessage(Text.literal("Бак повний"), true);
            } else {
                fuel += value;
                stack.decrementUnlessCreative(1, player);
                player.sendMessage(Text.literal("Паливо: " + fuel / 20 + " с"), true);
            }
        } else if (stack.isOf(DeadRailsMod.CARGO_WAGON_ITEM)) {
            boolean taken = !getWorld().getEntitiesByClass(CargoWagonEntity.class,
                new Box(getBlockPos()).expand(12), w -> w.isLinkedTo(this)).isEmpty();
            if (taken) {
                player.sendMessage(Text.literal("Вагон уже причеплено"), true);
            } else {
                CargoWagonEntity wagon = new CargoWagonEntity(DeadRailsMod.CARGO_WAGON, getWorld());
                wagon.link(this);
                getWorld().spawnEntity(wagon);
                stack.decrementUnlessCreative(1, player);
            }
        } else if (!hasPassengers()) {
            player.startRiding(this);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        int throttle = 0;
        ServerPlayerEntity driver = getFirstPassenger() instanceof ServerPlayerEntity p ? p : null;
        if (driver != null) {
            if (driver.getPlayerInput().forward()) throttle++;
            if (driver.getPlayerInput().backward()) throttle--;
        }
        if (throttle != 0 && fuel > 0) {
            fuel--;
            speed = Math.max(-0.15, Math.min(0.35, speed + throttle * 0.005));
        } else {
            speed *= 0.97; // інерція
            if (Math.abs(speed) < 0.005) speed = 0;
        }
        double fall = isOnGround() ? -0.04 : getVelocity().y - 0.04;
        setVelocity(-speed, fall, 0);
        move(MovementType.SELF, getVelocity());
        if (horizontalCollision) speed = 0;
        if (driver != null && age % 10 == 0) {
            driver.sendMessage(Text.literal("Паливо: " + fuel / 20 + " с | Швидкість: "
                + Math.round(Math.abs(speed) * 20) + " бл/с"), true);
        }
    }

    // Зламати: присісти й ударити
    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (isRemoved() || !(source.getAttacker() instanceof PlayerEntity p) || !p.isSneaking()) return false;
        dropStack(world, new ItemStack(DeadRailsMod.LOCOMOTIVE_ITEM));
        discard();
        return true;
    }

    @Override protected void readCustomDataFromNbt(NbtCompound nbt) { fuel = nbt.getInt("Fuel"); }
    @Override protected void writeCustomDataToNbt(NbtCompound nbt) { nbt.putInt("Fuel", fuel); }
}
