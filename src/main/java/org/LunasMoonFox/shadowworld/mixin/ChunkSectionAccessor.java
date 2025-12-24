package org.LunasMoonFox.shadowworld.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkSection.class)
public interface ChunkSectionAccessor {
    @Accessor("blockStateContainer") @Mutable
    void setBlockStateContainer(PalettedContainer<BlockState> container);

    @Accessor("nonEmptyBlockCount")
    void setNonEmptyBlockCount(short count);

    @Accessor("randomTickableBlockCount")
    void setRandomTickableBlockCount(short count);

    @Accessor("nonEmptyFluidCount")
    void setNonEmptyFluidCount(short count);
}

