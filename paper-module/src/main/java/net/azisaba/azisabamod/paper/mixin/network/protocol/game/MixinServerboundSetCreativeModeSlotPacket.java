package net.azisaba.azisabamod.paper.mixin.network.protocol.game;

import net.azisaba.azisabamod.paper.AzisabaModIntegration;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerboundSetCreativeModeSlotPacket.class)
public class MixinServerboundSetCreativeModeSlotPacket {
    @Inject(method = "<init>(SLnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    public void construct(short slotNum, ItemStack itemStack, CallbackInfo ci) {
        AzisabaModIntegration.reverseTransform(itemStack);
    }
}
