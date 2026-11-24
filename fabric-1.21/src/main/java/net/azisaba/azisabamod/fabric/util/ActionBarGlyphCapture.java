package net.azisaba.azisabamod.fabric.util;

import net.azisaba.azisabamod.fabric.Mod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class ActionBarGlyphCapture {
    private static final ThreadLocal<Set<Integer>> ACTIVE = new ThreadLocal<>();

    private Set<Integer> lastMissing = Set.of();

    public Component wrap(Component text) {
        return new ActionBarText(text);
    }

    public static void recordMissing(int codePoint) {
        Set<Integer> missing = ACTIVE.get();
        if (missing != null) {
            missing.add(codePoint);
        }
    }

    private final class ActionBarText implements Component {
        private final Component text;

        private ActionBarText(Component text) {
            this.text = text;
        }

        @Override
        public Style getStyle() {
            return text.getStyle();
        }

        @Override
        public ComponentContents getContents() {
            return text.getContents();
        }

        @Override
        public List<Component> getSiblings() {
            return text.getSiblings();
        }

        @Override
        public FormattedCharSequence getVisualOrderText() {
            FormattedCharSequence sequence = text.getVisualOrderText();
            // GUI text preparation can run after the Action Bar draw call returns.
            return sink -> {
                Set<Integer> previous = ACTIVE.get();
                Set<Integer> missing = new LinkedHashSet<>();
                ACTIVE.set(missing);
                boolean complete;
                try {
                    complete = sequence.accept(sink);
                } finally {
                    if (previous == null) {
                        ACTIVE.remove();
                    } else {
                        ACTIVE.set(previous);
                    }
                }

                if (!missing.equals(lastMissing)) {
                    lastMissing = missing;
                    if (!missing.isEmpty()) {
                        String codePoints = missing.stream()
                                .map(codePoint -> String.format(Locale.ROOT, "U+%04X", codePoint))
                                .collect(Collectors.joining(", "));
                        Mod.LOGGER.info("Action Bar missing glyphs: {}", codePoints);
                    }
                }
                return complete;
            };
        }
    }
}
