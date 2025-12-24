package org.LunasMoonFox.shadowworld.processed;

import net.minecraft.util.math.ChunkPos;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class ProcessedRegionStorage {
    private static final int REGION_SIZE = 32;
    private static final Map<Path, byte[]> regionCache = new HashMap<>();

    public static boolean isProcessed(Path dimensionRoot, ChunkPos pos) {
        Path file = getRegionFile(dimensionRoot, pos);
        byte[] data = regionCache.get(file);

        if (data == null) {
            data = loadRegion(file);
            regionCache.put(file, data);
        }

        int off = getOffset(pos);
        return data[off] == 1;
    }

    public static void markProcessed(Path dimensionRoot, ChunkPos pos) {
        Path file = getRegionFile(dimensionRoot, pos);
        byte[] data = regionCache.get(file);

        if (data == null) {
            data = loadRegion(file);
            regionCache.put(file, data);
        }

        int off = getOffset(pos);
        if (data[off] != 1) {
            data[off] = 1;
            saveRegion(file, data);
        }
    }

    public static void markUnprocessed(Path dimensionRoot, ChunkPos pos) {
        Path file = getRegionFile(dimensionRoot, pos);
        byte[] data = regionCache.get(file);
        if (data == null) {
            data = loadRegion(file);
            regionCache.put(file, data);
        }
        int off = getOffset(pos);
        data[off] = 0; // Сбрасываем
        saveRegion(file, data);
    }


    private static byte[] loadRegion(Path file) {
        byte[] data = new byte[1024];
        if (Files.exists(file)) {
            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
                raf.readFully(data);
            } catch (IOException ignored) {}
        }
        return data;
    }

    private static void saveRegion(Path file, byte[] data) {
        try {
            Files.createDirectories(file.getParent());
            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
                raf.write(data);
            }
        } catch (IOException ignored) {}
    }

    private static Path getRegionFile(Path dimensionRoot, ChunkPos pos) {
        // Использование Math.floorDiv исправляет баг восстановления 21-25 вместо 31
        int rx = Math.floorDiv(pos.x, 32);
        int rz = Math.floorDiv(pos.z, 32);
        return dimensionRoot.resolve("processed").resolve("r." + rx + "." + rz + ".dat");
    }

    private static int getOffset(ChunkPos pos) {
        // Правильный расчет смещения внутри 32x32
        return pos.getRegionRelativeX() + pos.getRegionRelativeZ() * REGION_SIZE;
    }

    public static void clearCache() {
        regionCache.clear();
    }
}
