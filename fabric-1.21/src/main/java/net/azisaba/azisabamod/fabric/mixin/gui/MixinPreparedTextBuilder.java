package net.azisaba.azisabamod.fabric.mixin.gui;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.azisaba.azisabamod.fabric.util.ActionBarGlyphCapture;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.SpecialGlyphs;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class MixinPreparedTextBuilder {
    @ModifyExpressionValue(method = "accept(ILnet/minecraft/network/chat/Style;I)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;getGlyph(ILnet/minecraft/network/chat/Style;)Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;"))
    private BakedGlyph azisabamod$recordMissingGlyph(BakedGlyph glyph, int index, Style style, int codePoint) {
        if (glyph.info() == SpecialGlyphs.MISSING) {
            ActionBarGlyphCapture.recordMissing(codePoint);
        }
        return glyph;
    }
}
