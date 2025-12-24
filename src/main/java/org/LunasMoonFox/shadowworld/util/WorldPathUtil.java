package org.LunasMoonFox.shadowworld.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.World;
import net.minecraft.registry.RegistryKey;
import java.nio.file.Path;

public final class WorldPathUtil {

    public static Path getDimensionRoot(MinecraftServer server, RegistryKey<World> worldKey) {
        Path root = server.getSavePath(WorldSavePath.ROOT);

        if (worldKey == World.OVERWORLD) {
            return root;
        } else if (worldKey == World.NETHER) {
            return root.resolve("DIM-1");
        } else if (worldKey == World.END) {
            return root.resolve("DIM1");
        }

        return root.resolve("dimensions")
                .resolve(worldKey.getValue().getNamespace())
                .resolve(worldKey.getValue().getPath());
    }
}
