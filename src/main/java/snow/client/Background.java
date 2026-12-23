package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** The snowy photo behind the home screen. */
public final class Background {
    private static final Identifier PHOTO =
            Identifier.fromNamespaceAndPath("snowclient", "textures/title.png");

    private Background() {}

    /** Fills the screen and keeps the photo's shape, cropping the edges. */
    public static void draw(GuiGraphics g) {
        float scale = Math.max(g.guiWidth() / 1280f, g.guiHeight() / 960f);
        int w = (int) Math.ceil(1280 * scale);
        int h = (int) Math.ceil(960 * scale);
        g.blit(RenderPipelines.GUI_TEXTURED, PHOTO,
                (g.guiWidth() - w) / 2, (g.guiHeight() - h) / 2, 0f, 0f, w, h, w, h);
    }
}
