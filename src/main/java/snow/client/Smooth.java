package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Smooth shapes, drawn from soft-edged pictures instead of single pixels. */
public final class Smooth {
    private static final Identifier CIRCLE = id("circle");
    private static final Identifier TRACK = id("track");
    private static final Identifier KNOB = id("knob");

    private Smooth() {}

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("snowclient", "textures/gui/" + name + ".png");
    }

    /** A box with corners of radius r, in any color. */
    public static void box(GuiGraphics g, int x, int y, int w, int h, int color, int r) {
        // Each corner is one quarter of the circle picture.
        for (int i = 0; i < 4; i++) {
            int right = i % 2;
            int low = i / 2;
            g.blit(RenderPipelines.GUI_TEXTURED, CIRCLE, x + right * (w - r), y + low * (h - r),
                    right * 32f, low * 32f, r, r, 32, 32, 64, 64, color);
        }
        g.fill(x + r, y, x + w - r, y + r, color);
        g.fill(x, y + r, x + w, y + h - r, color);
        g.fill(x + r, y + h - r, x + w - r, y + h, color);
    }

    /** The slim switch. "at" runs from 0 (off) to 1 (on) and moves the dot smoothly. */
    public static void toggle(GuiGraphics g, int x, int y, int trackColor, float at) {
        g.blit(RenderPipelines.GUI_TEXTURED, TRACK, x, y + 1, 0f, 0f, 16, 8, 64, 32, 64, 32, trackColor);
        g.pose().pushMatrix();
        g.pose().translate(x + at * 6f, y);
        g.blit(RenderPipelines.GUI_TEXTURED, KNOB, 0, 0, 0f, 0f, 10, 10, 40, 40, 40, 40);
        g.pose().popMatrix();
    }
}
