package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Colours, font and shapes chosen in the Settings tab. */
public final class Theme {
    public static final String[] ACCENT_NAMES = {"Light blue", "White", "Mint", "Purple", "Pink", "Red", "Orange", "Yellow", "Blue"};
    private static final int[] ACCENTS = {0x7FD4FF, 0xEAF6FF, 0x7FFFD0, 0xC4A8FF, 0xFF9FCF, 0xFF6B6B, 0xFFAA55, 0xFFE866, 0x5B8CFF};
    public static final String[] BACK_NAMES = {"Navy", "Black", "Charcoal", "Deep teal"};
    private static final int[] BACKS = {0x0C1724, 0x07090D, 0x1B1D21, 0x06191B};
    public static final String[] TEXT_NAMES = {"Ice", "White", "Sky", "Cream"};
    private static final int[] TEXTS = {0xEAF6FF, 0xFFFFFF, 0xB8E6FF, 0xFFF1D6};
    public static final String[] FONT_NAMES = {"Minecraft", "Uniform"};
    public static final String[] CORNER_NAMES = {"Rounded", "Square"};
    public static final String[] SIZE_NAMES = {"100%", "90%", "80%", "110%"};
    private static final float[] SIZES = {1.0f, 0.9f, 0.8f, 1.1f};
    public static final String[] OPACITY_NAMES = {"100%", "85%", "70%"};
    private static final int[] ALPHAS = {0xFF, 0xD9, 0xB3};


    public static final String[] SHAPE_NAMES = {"Plus", "Dot", "Square", "X"};
    public static final String[] CROSS_SIZE_NAMES = {"Small", "Medium", "Large"};
    public static final String[] HUD_COLOR_NAMES = {"Match accent", "White", "Red", "Green", "Yellow", "Pink", "Rainbow"};
    private static final int[] HUD_COLORS = {0, 0xFFFFFF, 0xFF6B6B, 0x7CFF7C, 0xFFE866, 0xFF9FCF, 0};
    public static final String[] HUD_SIZE_NAMES = {"Normal", "Large", "Small"};
    private static final float[] HUD_SIZES = {1.0f, 1.3f, 0.8f};
    public static final String[] HUD_BACK_NAMES = {"None", "Box"};
    public static final String[] TINT_NAMES = {"Off", "Warm", "Cool", "Pink", "Mint", "Night"};
    private static final int[] TINTS = {0, 0x22FF9933, 0x223399FF, 0x22FF66CC, 0x2233FFAA, 0x55000022};

    public static final String[] SKY_NAMES = {"Normal", "Sunset", "Starry night", "Aurora", "Galaxy", "Cotton candy", "Blood red"};
    // Each sky is: top color, horizon color, star brightness out of 100.
    private static final int[][] SKIES = {null,
            {0x5A4A9C, 0xFF9A5A, 0}, {0x050A1E, 0x16264A, 90}, {0x062B2E, 0x2FD6A0, 60},
            {0x1B0B3B, 0x6A3FB5, 100}, {0x8FB8FF, 0xFFB6E1, 0}, {0x2A0306, 0xB02020, 30}};

    /** The picked sky, or null for the normal game sky. */
    public static int[] sky() { return SKIES[Config.get("sky", SKIES.length)]; }

    private Theme() {}

    public static int crossSize() { return 3 + 2 * Config.get("crosshair.size", CROSS_SIZE_NAMES.length); }
    public static int crossColor() { return 0xFF000000 | ACCENTS[Config.get("crosshair.color", ACCENTS.length)]; }
    public static float hudSize() { return HUD_SIZES[Config.get("hudtext.size", HUD_SIZES.length)]; }
    public static int tint() { return TINTS[Config.get("tint", TINTS.length)]; }

    public static int hudColor() {
        int choice = Config.get("hudtext.color", HUD_COLOR_NAMES.length);
        if (choice == 0) return accent();
        if (choice == HUD_COLOR_NAMES.length - 1) {
            return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.6f, 1f);
        }
        return 0xFF000000 | HUD_COLORS[choice];
    }

    /** The screen shape being imitated, as width divided by height. */
    public static float stretchAspect() { return stretchPercent() / 100f; }

    /** The slider value: screen width divided by height, times 100. */
    public static int stretchPercent() {
        return Math.max(STRETCH_MIN, Math.min(STRETCH_MAX, Config.number("stretchPct", 133)));
    }

    public static final int STRETCH_MIN = 100;
    public static final int STRETCH_MAX = 240;

    /** The static FOV slider value, from 30 to 180. */
    public static int fov() { return Math.max(30, Math.min(180, Config.number("staticFov", 90))); }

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

    /** A box with curved ends for the menu. The Square corners setting still applies. */
    public static void oval(GuiGraphics g, int x, int y, int w, int h, int color, int radius) {
        int r = Config.get("corners", CORNER_NAMES.length) == 1 ? 0 : Math.min(radius, Math.min(w, h) / 2);
        if (r == 0) {
            g.fill(x, y, x + w, y + h, color);
        } else {
            Smooth.box(g, x, y, w, h, color, r);
        }
    }
}
