package org.LunasMoonFox.shadowworld.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.LunasMoonFox.shadowworld.processed.ProcessedRegionStorage;

import java.nio.file.Path;

public class ProcessedChunks {
    private static MinecraftServer currentServer;

    static {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            currentServer = null;
            ProcessedRegionStorage.clearCache();
        });
    }

    // Для BlockFeatureMixin (по умолчанию Overworld, если контекст неясен)
    public static boolean isProcessed(ChunkPos pos) {
        if (currentServer == null) return false;
        Path dimRoot = WorldPathUtil.getDimensionRoot(currentServer, World.OVERWORLD);
        return ProcessedRegionStorage.isProcessed(dimRoot, pos);
    }

    // Для StructureTemplateMixin (точная проверка измерения)
    @SuppressWarnings("resource")
    public static boolean isProcessed(ServerWorldAccess world, BlockPos pos) {
        MinecraftServer server = world.getServer();
        if (server == null) return false;

        // Ключевое исправление: получаем путь текущего измерения
        Path dimRoot = WorldPathUtil.getDimensionRoot(server, world.toServerWorld().getRegistryKey());
        return ProcessedRegionStorage.isProcessed(dimRoot, new ChunkPos(pos));
    }
}
