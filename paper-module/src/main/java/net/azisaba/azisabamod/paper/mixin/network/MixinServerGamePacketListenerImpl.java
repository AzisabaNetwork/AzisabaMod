package net.azisaba.azisabamod.paper.mixin.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.azisaba.azisabamod.paper.AzisabaModIntegration;
import net.minecraft.network.HashedStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {
    @Shadow public ServerPlayer player;

    @WrapOperation(method = "handleContainerClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setRemoteSlotUnsafe(ILnet/minecraft/network/HashedStack;)V"))
    private void azisabamod$receiveSlotHash(AbstractContainerMenu menu, int slot, HashedStack hash, Operation<Void> original) {
        original.call(menu, slot, azisabamod$forClientView(hash));
    }

    @WrapOperation(method = "handleContainerClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setRemoteCarried(Lnet/minecraft/network/HashedStack;)V"))
    private void azisabamod$receiveCarriedHash(AbstractContainerMenu menu, HashedStack hash, Operation<Void> original) {
        original.call(menu, azisabamod$forClientView(hash));
    }

    @Unique
    private HashedStack azisabamod$forClientView(HashedStack hash) {
        if (AzisabaModIntegration.isModded(player.getUUID())) {
            return hash;
        }
        // RemoteSlot still caches the original server stack when the client hash matches.
        return (stack, hasher) -> hash.matches(
                !stack.isEmpty() && AzisabaModIntegration.isCustomItem(stack)
                        ? AzisabaModIntegration.transform(stack.copy())
                        : stack,
                hasher
        );
    }
}
