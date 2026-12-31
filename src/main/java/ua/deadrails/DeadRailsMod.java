package ua.deadrails;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class DeadRailsMod implements ModInitializer {
    public static final String MOD_ID = "dead_rails";

    public static final Item SCRAP_METAL = registerItem("scrap_metal");
    public static final Item TRAIN_PARTS = registerItem("train_parts");
    public static final Item COAL_BRIQUETTE = registerItem("coal_briquette");
    public static final Item LOCOMOTIVE_CORE = registerItem("locomotive_core");

    public static final Item LOCOMOTIVE_ITEM = registerItem("locomotive", LocomotiveItem::new);
    public static final Item CARGO_WAGON_ITEM = registerItem("cargo_wagon", Item::new);

    public static final EntityType<LocomotiveEntity> LOCOMOTIVE =
        registerEntity("locomotive", LocomotiveEntity::new);
    public static final EntityType<CargoWagonEntity> CARGO_WAGON =
        registerEntity("cargo_wagon", CargoWagonEntity::new);

    public static final RegistryKey<ItemGroup> MAIN_GROUP_KEY =
        RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "main"));

    public static final ItemGroup MAIN_GROUP = Registry.register(
        Registries.ITEM_GROUP, MAIN_GROUP_KEY,
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(LOCOMOTIVE_CORE))
            .displayName(Text.translatable("itemGroup.dead_rails.main"))
            .build()
    );

    private static Item registerItem(String name) {
        return registerItem(name, Item::new);
    }

    private static Item registerItem(String name, Function<Item.Settings, Item> factory) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, factory.apply(new Item.Settings().registryKey(key)));
    }

    private static <T extends Entity> EntityType<T> registerEntity(String name, EntityType.EntityFactory<T> factory) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, id,
            EntityType.Builder.create(factory, SpawnGroup.MISC)
                .dimensions(2.0F, 1.8F)
                .passengerAttachments(1.3F)
                .maxTrackingRange(10)
                .trackingTickInterval(1)
                .build(key));
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(MAIN_GROUP_KEY).register(entries -> {
            entries.add(SCRAP_METAL);
            entries.add(TRAIN_PARTS);
            entries.add(COAL_BRIQUETTE);
            entries.add(LOCOMOTIVE_CORE);
            entries.add(LOCOMOTIVE_ITEM);
            entries.add(CARGO_WAGON_ITEM);
        });
        System.out.println("[DEAD RAILS] 0.4.0 initialized");
    }
}
