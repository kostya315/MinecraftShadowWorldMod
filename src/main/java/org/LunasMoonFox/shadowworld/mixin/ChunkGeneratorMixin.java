package org.LunasMoonFox.shadowworld.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.*;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.LunasMoonFox.shadowworld.processed.ProcessedRegionStorage;
import org.LunasMoonFox.shadowworld.util.WorldPathUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.Optional;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {

    @Inject(method = "generateFeatures", at = @At("HEAD"))
    private void onGenerateFeaturesHead(StructureWorldAccess world, Chunk chunk, StructureAccessor accessor, CallbackInfo ci) {
        @SuppressWarnings("resource")
        ServerWorld serverWorld = world.toServerWorld();
        Path dimRoot = WorldPathUtil.getDimensionRoot(serverWorld.getServer(), serverWorld.getRegistryKey());

        boolean wasProcessed = ProcessedRegionStorage.isProcessed(dimRoot, chunk.getPos());

        // Очищаем ТОЛЬКО если чанк еще никогда не обрабатывался.
        // Если чанк в режиме восстановления (wasProcessed == true), HEAD его не трогает.
        if (!wasProcessed) {
            int cutY = chunk.getBottomY() + 16;
            processChunkClearing(chunk, cutY);
        }
    }

    @Inject(method = "generateFeatures", at = @At("TAIL"))
    private void onGenerateFeaturesTail(StructureWorldAccess world, Chunk chunk, StructureAccessor accessor, CallbackInfo ci) {
        @SuppressWarnings("resource")
        ServerWorld serverWorld = world.toServerWorld();
        Path dimRoot = WorldPathUtil.getDimensionRoot(serverWorld.getServer(), serverWorld.getRegistryKey());

        // Если чанк был в режиме восстановления (мы разрешили ванилле всё построить в HEAD),
        // то теперь, когда ванилла закончила (TAIL), мы сбрасываем флаг в 0.
        // Это заставит систему при СЛЕДУЮЩЕЙ прогрузке (или генерации фич) снова его обрезать.
        if (ProcessedRegionStorage.isProcessed(dimRoot, chunk.getPos())) {
            ProcessedRegionStorage.markUnprocessed(dimRoot, chunk.getPos());
        }
    }


    @Unique
    private void processChunkClearing(Chunk chunk, int cutY) {
        // 1. Очистка секций блоков (уже работает)
        ChunkSection[] sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; i++) {
            ChunkSection section = sections[i];
            if (section == null || section.isEmpty()) continue;
            int sectionY = chunk.sectionIndexToCoord(i) << 4;
            if (sectionY >= cutY) nukeSection(section);
        }

        // 2. Очистка уже созданных Block Entities
        for (net.minecraft.util.math.BlockPos pos : new java.util.HashSet<>(chunk.getBlockEntityPositions())) {
            if (pos.getY() >= cutY) {
                chunk.removeBlockEntity(pos);
            }
        }

        // 3. ГЛУБОКАЯ ОЧИСТКА (Специфично для 1.21+)
        if (chunk instanceof net.minecraft.world.chunk.ProtoChunk proto) {
            // 1. Очищаем NBT блоков (спавнеры и сундуки)
            proto.getBlockEntityNbts().keySet().removeIf(pos -> pos.getY() >= cutY);

            // 2. Очищаем сущности (мобы и т.д.)
            proto.getEntities().removeIf(nbt -> {
                // В новом API getList(String) возвращает просто NbtList без второго аргумента
                // А getDouble(int) теперь возвращает Optional<Double>
                if (nbt.contains("Pos")) {
                    Optional<NbtList> posList = nbt.getList("Pos");
                    return posList.map(list -> {
                        if (list.size() > 1) {
                            double y = list.getDouble(1).orElse(0.0);
                            return y >= (double) cutY;
                        }
                        return false;
                    }).orElse(false);

                }
                return false;
            });
        }
    }


    @Unique
    private void nukeSection(ChunkSection section) {
        PaletteProvider<BlockState> provider = PaletteProvider.forBlockStates(Block.STATE_IDS);
        PalettedContainer<BlockState> airContainer = new PalettedContainer<>(Blocks.AIR.getDefaultState(), provider);
        ((ChunkSectionAccessor)section).setBlockStateContainer(airContainer);
        ((ChunkSectionAccessor)section).setNonEmptyBlockCount((short)0);
        ((ChunkSectionAccessor)section).setRandomTickableBlockCount((short)0);
        ((ChunkSectionAccessor)section).setNonEmptyFluidCount((short)0);
    }
}
