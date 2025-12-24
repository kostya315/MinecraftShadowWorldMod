package org.LunasMoonFox.shadowworld.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ProtoChunk;
import org.LunasMoonFox.shadowworld.util.ProcessedChunks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Map;

@Mixin(ProtoChunk.class)
public abstract class BlockFeatureMixin {

    @Unique
    private Boolean shadowWorld$isProcessedCache = null;

    @Unique
    private boolean shadowWorld$shouldSkip() {
        if (shadowWorld$isProcessedCache == null) {
            shadowWorld$isProcessedCache = ProcessedChunks.isProcessed(((ProtoChunk)(Object)this).getPos());
        }
        return shadowWorld$isProcessedCache;
    }

    @SuppressWarnings("UnreachableCode")
    @Inject(method = "setBlockState", at = @At("HEAD"), cancellable = true)
    private void cancelBlockAboveCut(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        // Если чанк помечен как 1 — это режим восстановления.
        // ВЫКЛЮЧАЕМ обрезку, иначе структуры превратятся в воздух.
        if (ProcessedChunks.isProcessed(new ChunkPos(pos))) return;

        int cutY = ((ProtoChunk)(Object)this).getBottomY() + 16;
        if (pos.getY() >= cutY) {
            cir.setReturnValue(Blocks.AIR.getDefaultState());
        }
    }

    @SuppressWarnings("UnreachableCode")
    @Inject(method = "setBlockEntity", at = @At("HEAD"), cancellable = true)
    private void cancelBlockEntity(BlockEntity blockEntity, CallbackInfo ci) {
        if (shadowWorld$shouldSkip()) return;

        int cutY = ((ProtoChunk)(Object)this).getBottomY() + 16;
        if (blockEntity.getPos().getY() >= cutY) {
            // Полностью отменяем добавление BlockEntity в чанк
            ci.cancel();
        }
    }

    @SuppressWarnings("UnreachableCode")
    @Inject(method = "getPackedBlockEntityNbt", at = @At("HEAD"), cancellable = true)
    private void cancelNbt(BlockPos pos, RegistryWrapper.WrapperLookup registries, CallbackInfoReturnable<NbtCompound> cir) {
        if (shadowWorld$shouldSkip()) return;

        int cutY = ((ProtoChunk)(Object)this).getBottomY() + 16;
        if (pos.getY() >= cutY) cir.setReturnValue(null);
    }

    @Inject(method = "getBlockEntityNbts", at = @At("HEAD"), cancellable = true)
    private void onGetBlockEntityNbts(CallbackInfoReturnable<Map<BlockPos, NbtCompound>> cir) {
        if (shadowWorld$shouldSkip()) return;
        cir.setReturnValue(Collections.emptyMap());
    }

    @SuppressWarnings("UnreachableCode")
    @Inject(method = "addEntity*", at = @At("HEAD"), cancellable = true)
    private void onAddEntity(net.minecraft.nbt.NbtCompound nbt, CallbackInfo ci) {
        if (shadowWorld$shouldSkip()) return;

        // В ProtoChunk сущности хранятся в NBT. Извлекаем координаты из списка "Pos"
        nbt.getList("Pos").ifPresent(posList -> {
            if (posList.size() > 1) {
                double y = posList.getDouble(1).orElse(0.0);
                int cutY = ((net.minecraft.world.chunk.Chunk)(Object)this).getBottomY() + 16;
                if (y >= cutY) {
                    ci.cancel();
                }
            }
        });

    }



}
