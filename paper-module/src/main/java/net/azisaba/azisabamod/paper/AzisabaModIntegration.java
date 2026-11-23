package net.azisaba.azisabamod.paper;

import net.azisaba.azisabamod.paper.mixin.world.item.ItemStackAccessor;
import net.azisaba.azisabamod.paper.util.ItemStackUtils;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class AzisabaModIntegration {
    public static final Logger LOGGER = LoggerFactory.getLogger(AzisabaModIntegration.class);
    public static final Set<UUID> INTEGRATION_ENABLED = Collections.synchronizedSet(new HashSet<>());

    public static boolean isModded(@NotNull UUID id) {
        return INTEGRATION_ENABLED.contains(id);
    }

    public static boolean isCustomItem(@Nullable ItemStack itemStack) {
        if (itemStack == null) return false;
        return itemStack.getItemHolder().getRegisteredName().startsWith("azisaba:");
    }

    public static boolean isCustomItem(@NotNull Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("azisaba");
    }

    public static boolean isTransformedItem(@Nullable ItemStack itemStack) {
        if (itemStack == null) return false;
        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return false;
        return customData.contains("AMI|ItemData");
    }

    /**
     * Reverse-transforms an item stack that was transformed by {@link #transform(ItemStack)}.
     * @param itemStack the item
     * @return the item (same item)
     */
    public static ItemStack reverseTransform(@Nullable ItemStack itemStack) {
        if (itemStack == null) return null;
        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return null;
        CompoundTag tag = customData.copyTag();
        CompoundTag itemDataTag = tag.getCompoundOrEmpty("AMI|ItemData");
        if (itemDataTag.isEmpty()) return itemStack;
        String itemId = itemDataTag.getString("id").orElse(null);
        if (itemId == null) return itemStack;
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(Identifier.parse(itemId));
        if (item.isEmpty()) return itemStack;
        ItemStackAccessor accessor = (ItemStackAccessor) (Object) itemStack;
        accessor.setItem(item.get());
        accessor.setComponents(new PatchedDataComponentMap(item.get().components()));
        Tag patchTag = itemDataTag.get("patch");
        if (patchTag != null) {
            itemStack.applyComponents(ItemStackUtils.fromTag(patchTag));
        }
        tag.remove("AMI|ItemData");
        if (tag.isEmpty()) {
            itemStack.remove(DataComponents.CUSTOM_DATA);
        } else {
            itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        if (!tag.getBooleanOr("had_custom_name", true)) {
            itemStack.remove(DataComponents.CUSTOM_NAME);
        }
        return itemStack;
    }

    /**
     * Transforms the given item stack to a fallback item if it is a custom item.
     * This method modifies the given item stack in place.
     * @param itemStack the item stack to transform
     * @return the transformed item stack
     */
    public static ItemStack transform(@Nullable ItemStack itemStack) {
        if (!isCustomItem(itemStack)) return itemStack;
        Item originalItem = itemStack.getItem();
        Item fallback = AzisabaItems.FALLBACK.getOrDefault(originalItem, Items.STONE);
        ItemStackAccessor accessor = ((ItemStackAccessor) (Object) itemStack);
        accessor.setItem(fallback);
        DataComponentPatch patch = itemStack.getComponentsPatch();
        accessor.setComponents(new PatchedDataComponentMap(fallback.components()));
        itemStack.applyComponents(patch);
        boolean hasCustomName = itemStack.has(DataComponents.CUSTOM_NAME);
        if (!hasCustomName) {
            itemStack.set(DataComponents.CUSTOM_NAME, Component.translatable(originalItem.getDescriptionId()));
        }
        itemStack.update(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()), data -> data.update(tag -> {
            CompoundTag itemDataTag = new CompoundTag();
            itemDataTag.putString("id", BuiltInRegistries.ITEM.getKey(originalItem).toString());
            itemDataTag.put("patch", ItemStackUtils.toTag(patch));
            itemDataTag.putBoolean("had_custom_name", hasCustomName);
            tag.put("AMI|ItemData", itemDataTag);
        }));
        return itemStack;
    }

    public static void transform(@Nullable Component component) {
        if (component == null) return;
        if (component.getStyle().getHoverEvent() instanceof HoverEvent.ShowItem(ItemStack item)) {
            transform(item);
        }
        component.getSiblings().forEach(AzisabaModIntegration::transform);
        if (component.getContents() instanceof TranslatableContents translatableContents) {
            for (Object arg : translatableContents.getArgs()) {
                if (arg instanceof Component) {
                    transform((Component) arg);
                }
            }
        }
    }

    public static boolean isCustomBlock(@Nullable BlockState blockState) {
        return blockState != null && BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getNamespace().equals("azisaba");
    }

    public static BlockState getFallbackBlockState(@Nullable BlockState blockState) {
        if (blockState == null) return null;
        Block originalBlock = blockState.getBlock();
        if (!BuiltInRegistries.BLOCK.getKey(originalBlock).getNamespace().equals("azisaba")) return blockState;
        Block fallback = AzisabaBlocks.FALLBACK.getOrDefault(originalBlock, Blocks.STONE);
        return fallback.defaultBlockState();
    }
}
