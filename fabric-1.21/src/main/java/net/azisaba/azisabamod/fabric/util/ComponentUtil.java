package net.azisaba.azisabamod.fabric.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ComponentUtil {
    public static @NotNull MutableComponent stacktraceComponent(Throwable t) {
        MutableComponent component = Component.literal(t.getClass().getTypeName() + ": " + t.getMessage() + "\n");
        int collapsedInternals = 0;
        for (StackTraceElement element : t.getStackTrace()) {
            if (element.getClassName().startsWith("net.minecraft.") || element.getClassName().startsWith("org.lwjgl.") || element.getClassName().startsWith("com.mojang.")) {
                collapsedInternals++;
                continue;
            }
            if (collapsedInternals > 0) {
                component.append(Component.literal("  <" + collapsedInternals + " Minecraft classes hidden>\n"));
                collapsedInternals = 0;
            }
            component.append(Component.literal("  at " + element));
            component.append(Component.literal("\n"));
        }
        if (collapsedInternals > 0) {
            component.append(Component.literal("  <" + collapsedInternals + " Minecraft classes hidden>\n"));
        }
        if (t.getCause() != null) {
            component.append("Caused by: ");
            component.append(stacktraceComponent(t.getCause()));
        }
        return component;
    }

    public static @Nullable  String tryCollapseToString(Component component) {
        if (component.getContents() instanceof PlainTextContents plainTextContents) {
            if (component.getSiblings().isEmpty() && component.getStyle().isEmpty()) {
                return plainTextContents.text();
            }
        }
        return null;
    }
}
