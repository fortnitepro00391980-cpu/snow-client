package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Colours, font and shapes chosen in the Settings tab. */
public final class Theme {
    public static final String[] ACCENT_NAMES = {"Light blue", "White", "Mint", "Purple", "Pink"};
    private static final int[] ACCENTS = {0x7FD4FF, 0xEAF6FF, 0x7FFFD0, 0xC4A8FF, 0xFF9FCF};
    public static final String[] BACK_NAMES = {"Black", "Navy", "Charcoal", "Deep teal"};
    private static final int[] BACKS = {0x07090D, 0x0A1426, 0x1B1D21, 0x06191B};
    public static final String[] TEXT_NAMES = {"Ice", "White", "Sky", "Cream"};
    private static final int[] TEXTS = {0xEAF6FF, 0xFFFFFF, 0xB8E6FF, 0xFFF1D6};
    public static final String[] FONT_NAMES = {"Minecraft", "Uniform"};
    public static final String[] CORNER_NAMES = {"Rounded", "Square"};
    public static final String[] SIZE_NAMES = {"100%", "90%", "80%", "110%"};
    private static final float[] SIZES = {1.0f, 0.9f, 0.8f, 1.1f};
    public static final String[] OPACITY_NAMES = {"100%", "85%", "70%"};
    private static final int[] ALPHAS = {0xFF, 0xD9, 0xB3};

    public static final String[] STRETCH_NAMES = {"4:3", "5:4", "16:10"};
    private static final float[] STRETCHES = {4f / 3f, 5f / 4f, 16f / 10f};

    private Theme() {}

    /** The screen shape being imitated, as width divided by height. */
    public static float stretchAspect() { return STRETCHES[Config.get("stretch", STRETCHES.length)]; }

    public static int accent() { return 0xFF000000 | ACCENTS[Config.get("accent", ACCENTS.length)]; }
    public static int text() { return 0xFF000000 | TEXTS[Config.get("text", TEXTS.length)]; }
    public static int back() { return (ALPHAS[Config.get("opacity", ALPHAS.length)] << 24) | BACKS[Config.get("background", BACKS.length)]; }
    public static float size() { return SIZES[Config.get("size", SIZES.length)]; }

    public static Component label(String value) {
        if (Config.get("font", FONT_NAMES.length) == 0) return Component.literal(value);
        FontDescription uniform = new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"));
        return Component.literal(value).withStyle(Style.EMPTY.withFont(uniform));
    }

    /** The snowflake logo, drawn as a one-character font. */
    public static MutableComponent logo() {
        FontDescription font = new FontDescription.Resource(Identifier.fromNamespaceAndPath("snowclient", "logo"));
        return Component.literal("\uE000").withStyle(Style.EMPTY.withFont(font).withColor(0xFFFFFF));
    }

    public static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (Config.get("corners", CORNER_NAMES.length) == 1) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
