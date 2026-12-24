package snow.client;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/** The green (on) and red (off) buttons, about 15 wide and 11 tall, in several looks. */
public final class Toggle {
    public static final String[] STYLES = {"Slim", "Shaded", "Flat", "Switch", "Round", "Gem"};
    // How far each button has faded from red (0) to green (1), and when it was last drawn.
    private static final Map<String, Float> FADE = new HashMap<>();
    private static final Map<String, Long> SEEN = new HashMap<>();

    private Toggle() {}

    public static void draw(GuiGraphics g, String id, boolean on, boolean hover, int x, int y) {
        long now = System.currentTimeMillis();
        float goal = on ? 1f : 0f;
        float at = FADE.getOrDefault(id, goal);
        float step = Math.min(150, now - SEEN.getOrDefault(id, now)) / 150f;
        at = at < goal ? Math.min(goal, at + step) : Math.max(goal, at - step);
        FADE.put(id, at);
        SEEN.put(id, now);

        int top = mix(0xFFF4757A, 0xFF5FE08F, at);
        int bottom = mix(0xFFB92E35, 0xFF24964C, at);
        int edge = mix(0xFF872027, 0xFF176B35, at);
        if (Config.get("buttons", STYLES.length) == 0) {
            slim(g, at, hover, x, y + 1);
            return;
        }

        // Drawn at full size, then shrunk.
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.7f, 0.7f);
        x = 0;
        y = 0;
        if (hover) g.fill(x - 1, y - 1, x + 23, y + 17, 0x66FFFFFF);

        switch (Config.get("buttons", STYLES.length)) {
            case 2 -> g.fill(x, y, x + 22, y + 16, mix(0xFFE5484D, 0xFF35C76A, at));
            case 3 -> {
                g.fillGradient(x, y + 2, x + 22, y + 14, bottom, top);
                int knob = x + Math.round(at * 10);
                g.fillGradient(knob, y, knob + 12, y + 16, 0xFFFFFFFF, 0xFFB8C4D0);
            }
            case 4 -> rows(g, x + 3, y, new int[]{5, 3, 2, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 2, 3, 5}, top, bottom);
            case 5 -> rows(g, x + 3, y, new int[]{7, 6, 5, 4, 3, 2, 1, 0, 0, 1, 2, 3, 4, 5, 6, 7}, top, bottom);
            default -> {
                g.fillGradient(x, y + 1, x + 22, y + 15, top, bottom);
                g.fill(x + 1, y, x + 21, y + 1, mix(0xFFFF9DA1, 0xFF8CF0B0, at));
                g.fill(x + 1, y + 13, x + 21, y + 16, edge);
            }
        }
        g.pose().popMatrix();
    }

    /** A small dark switch with a white dot: left is off, right is on. */
    private static void slim(GuiGraphics g, float at, boolean hover, int x, int y) {
        int track = mix(hover ? 0xFF484856 : 0xFF383842, 0xFF35C76A, at);
        Smooth.toggle(g, x, y, track, at);
    }

    /** Draws a 16 by 16 shape one row at a time, shading from top to bottom. */
    private static void rows(GuiGraphics g, int x, int y, int[] inset, int top, int bottom) {
        for (int i = 0; i < inset.length; i++) {
            g.fill(x + inset[i], y + i, x + 16 - inset[i], y + i + 1, mix(top, bottom, i / 15f));
        }
    }

    private static int mix(int from, int to, float part) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = (from >>> shift) & 0xFF;
            int b = (to >>> shift) & 0xFF;
            out |= Math.round(a + (b - a) * part) << shift;
        }
        return out;
    }
}
