package ua.deadrails;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class DeadRailsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(DeadRailsMod.LOCOMOTIVE, c -> new TrainRenderer<>(c, true));
        EntityRendererRegistry.register(DeadRailsMod.CARGO_WAGON, c -> new TrainRenderer<>(c, false));
    }
}
