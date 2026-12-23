package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** The launcher that opens with V. */
public class MenuScreen extends Screen {
    private static final int W = 340;
    private static final int H = 230;
    private static final String[] TABS = {"Visual", "HUD", "Utility", "Skins", "Settings"};
    private static final String[][] MODULES = {
            {"Fullbright", "Zoom"},
            {"FPS", "Coordinates", "Keystrokes", "Armor status"},
            {"Toggle sprint", "Totem counter", "Name logo"}};
    private static int tab;
    private static int skinPage;

    /** One clickable thing: position, size and what it does. */
    private record Button(int x, int y, int w, int h, Runnable action) {}

    private final List<Button> buttons = new ArrayList<>();

    public MenuScreen() {
        super(Component.literal("Snow Client"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    private float scale() {
        return Math.min(Theme.size(), Math.min(width / (float) W, height / (float) H));
    }

    private int left() { return Math.round((width / scale() - W) / 2); }
    private int top() { return Math.round((height / scale() - H) / 2); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        buttons.clear();
        float s = scale();
        int x = left();
        int y = top();
        g.pose().pushMatrix();
        g.pose().scale(s, s);

        Theme.box(g, x, y, W, H, Theme.back());
        g.drawString(font, Theme.logo(), x + 10, y + 10, 0xFFFFFFFF, false);
        write(g, "SNOW CLIENT", x + 22, y + 10, Theme.accent());
        write(g, "V or Esc to close", x + W - 110, y + 10, 0xFF8FA9BD);

        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(g, TABS[i], x + 8, y + 30 + i * 24, 80, 20, tab == i, () -> tab = index);
        }

        int cx = x + 98;
        int cy = y + 30;
        int cw = W - 106;
        if (tab < MODULES.length) {
            for (String name : MODULES[tab]) {
                Theme.box(g, cx, cy, cw, 22, 0xFF10161F);
                write(g, name, cx + 8, cy + 7, Theme.text());
                boolean on = Config.on(name);
                Theme.box(g, cx + cw - 32, cy + 5, 24, 12, on ? Theme.accent() : 0xFF2A3542);
                Theme.box(g, cx + cw - (on ? 18 : 30), cy + 7, 8, 8, on ? 0xFF04121C : 0xFFEAF6FF);
                buttons.add(new Button(cx, cy, cw, 22, () -> Config.toggle(name)));
                cy += 25;
            }
            if (tab == 0) write(g, "Hold C to zoom", cx, cy + 4, 0xFF8FA9BD);
        } else if (TABS[tab].equals("Skins")) {
            skins(g, cx, cy, cw);
        } else {
            setting(g, "Accent color", "accent", Theme.ACCENT_NAMES, cx, cy, cw);
            setting(g, "Background", "background", Theme.BACK_NAMES, cx, cy + 23, cw);
            setting(g, "Text color", "text", Theme.TEXT_NAMES, cx, cy + 46, cw);
            setting(g, "Font", "font", Theme.FONT_NAMES, cx, cy + 69, cw);
            setting(g, "Corners", "corners", Theme.CORNER_NAMES, cx, cy + 92, cw);
            setting(g, "Menu size", "size", Theme.SIZE_NAMES, cx, cy + 115, cw);
            setting(g, "Opacity", "opacity", Theme.OPACITY_NAMES, cx, cy + 138, cw);
            button(g, "Reset to default", cx, cy + 163, cw, 20, false, Config::reset);
        }
        g.pose().popMatrix();
    }

    private void skins(GuiGraphics g, int x, int y, int w) {
        List<String> files = Skins.list();
        int pages = Math.max(1, (files.size() + 3) / 4);
        skinPage %= pages;
        write(g, "Only you see this skin.", x, y, 0xFF8FA9BD);
        y += 14;
        button(g, "My real skin", x, y, w, 20, Skins.selected().isEmpty(), () -> Skins.select(""));
        y += 23;
        for (int i = skinPage * 4; i < Math.min(files.size(), skinPage * 4 + 4); i++) {
            String file = files.get(i);
            String shown = file.length() > 32 ? file.substring(0, 32) + "..." : file;
            button(g, shown, x, y, w, 20, file.equals(Skins.selected()), () -> Skins.select(file));
            y += 23;
        }
        if (files.isEmpty()) write(g, "Put skin .png files in the folder.", x, y + 4, Theme.text());
        int bottom = top() + H - 50;
        button(g, "Arms: " + (Skins.slim() ? "Slim" : "Wide"), x, bottom, w / 2 - 2, 20, false, Skins::toggleSlim);
        button(g, "Page " + (skinPage + 1) + "/" + pages, x + w / 2 + 2, bottom, w / 2 - 2, 20, false, () -> skinPage++);
        button(g, "Open skins folder", x, bottom + 23, w, 20, false, Skins::openFolder);
    }

    private void setting(GuiGraphics g, String title, String key, String[] names, int x, int y, int w) {
        button(g, title + ": " + names[Config.get(key, names.length)], x, y, w, 20, false,
                () -> Config.next(key, names.length));
    }

    private void button(GuiGraphics g, String text, int x, int y, int w, int h, boolean selected, Runnable action) {
        Theme.box(g, x, y, w, h, selected ? Theme.accent() : 0xFF10161F);
        write(g, text, x + 8, y + 6, selected ? 0xFF04121C : Theme.text());
        buttons.add(new Button(x, y, w, h, action));
    }

    private void write(GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(font, Theme.label(text), x, y, color, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() / scale();
        double my = event.y() / scale();
        if (event.button() == 0) {
            for (Button b : buttons) {
                if (mx >= b.x() && mx < b.x() + b.w() && my >= b.y() && my < b.y() + b.h()) {
                    b.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SnowClient.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
