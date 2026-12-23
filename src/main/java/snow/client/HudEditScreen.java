package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag the armor status to where you want it. */
public class HudEditScreen extends Screen {
    private boolean dragging;
    private int x = -1;
    private int y;
    private double grabX;
    private double grabY;

    public HudEditScreen() {
        super(Component.literal("Move armor status"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (x < 0) {
            x = Hud.armorX(g);
            y = Hud.armorY(g);
        }
        g.drawCenteredString(font, "Drag the armor, then press Esc to save", width / 2, height / 3, Theme.text());
        g.fill(x - 2, y - 2, x + Hud.ARMOR_W, y + Hud.ARMOR_H, 0x557FD4FF);
        if (minecraft.player != null) Hud.armor(g, minecraft, x, y, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && event.x() >= x && event.x() < x + Hud.ARMOR_W
                && event.y() >= y && event.y() < y + Hud.ARMOR_H) {
            dragging = true;
            grabX = event.x() - x;
            grabY = event.y() - y;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        x = (int) Math.max(0, Math.min(event.x() - grabX, width - Hud.ARMOR_W));
        y = (int) Math.max(0, Math.min(event.y() - grabY, height - Hud.ARMOR_H));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        if (x >= 0) {
            Config.set("hud.armor.x", Integer.toString(x));
            Config.set("hud.armor.y", Integer.toString(y));
        }
        super.onClose();
    }
}
