package net.azisaba.azisabamod.paper.util;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;

public class ItemStackUtils {
    public static @NotNull Tag toTag(@NotNull DataComponentPatch patch) {
        return DataComponentPatch.CODEC.encodeStart(NbtOps.INSTANCE, patch).getOrThrow();
    }

    public static @NotNull DataComponentPatch fromTag(@NotNull Tag tag) {
        return DataComponentPatch.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
    }
}
