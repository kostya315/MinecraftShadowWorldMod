package org.LunasMoonFox.shadowworld;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import org.LunasMoonFox.shadowworld.processed.ProcessedRegionStorage;
import org.LunasMoonFox.shadowworld.util.WorldPathUtil;

import java.nio.file.Path;

public class Shadowworld implements ModInitializer {

    @Override
    public void onInitialize() {
        System.out.println("ShadowWorld initialized with post-load cleanup!");

        // Регистрация события CHUNK_LOAD
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> markChunkProcessed(world, chunk.getPos()));
    }

    private void markChunkProcessed(ServerWorld world, ChunkPos pos) {
        if (world == null || pos == null) return;
        Path dimRoot = WorldPathUtil.getDimensionRoot(world.getServer(), world.getRegistryKey());
        ProcessedRegionStorage.markProcessed(dimRoot, pos);
    }
}
