package net.azisaba.azisabamod.fabric.mixin.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.azisaba.azisabamod.fabric.util.ActionBarGlyphCapture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public abstract class MixinGui {
    @Unique
    private final ActionBarGlyphCapture azisabamod$actionBarGlyphs = new ActionBarGlyphCapture();

    @WrapOperation(method = "renderOverlayMessage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void azisabamod$captureActionBar(GuiGraphics graphics, Font font, Component text,
                                            int x, int y, int width, int color, Operation<Void> original) {
        original.call(graphics, font, azisabamod$actionBarGlyphs.wrap(text), x, y, width, color);
    }
}
