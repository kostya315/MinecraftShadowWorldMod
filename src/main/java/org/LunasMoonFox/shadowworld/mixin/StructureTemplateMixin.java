package org.LunasMoonFox.shadowworld.mixin;

import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import org.LunasMoonFox.shadowworld.util.ProcessedChunks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void onPlace(ServerWorldAccess world, BlockPos pos, BlockPos pivot, StructurePlacementData placementData, Random random, int i, CallbackInfoReturnable<Boolean> cir) {
        // Если точка установки блока находится в уже восстановленном чанке — разрешаем
        if (ProcessedChunks.isProcessed(world, pos)) return;

        int cutY = world.getBottomY() + 16;
        if (pos.getY() >= cutY) {
            cir.setReturnValue(false); // Иначе - блокируем структуру
        }
    }

    @Inject(method = "spawnEntities", at = @At("HEAD"), cancellable = true)
    private void onSpawnEntities(ServerWorldAccess world, BlockPos pos, BlockMirror mirror, BlockRotation rotation, BlockPos pivot, BlockBox area, boolean initializeMobs, ErrorReporter errorReporter, CallbackInfo ci) {
        if (ProcessedChunks.isProcessed(world, pos)) return;

        int cutY = world.getBottomY() + 16;
        if (pos.getY() >= cutY) ci.cancel();
    }
}
