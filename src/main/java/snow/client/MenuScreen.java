package snow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The launcher that opens with V. */
public class MenuScreen extends Screen {
    private static final int W = 400;
    private static final int H = 250;
    private static final String[] TABS = {"Visual", "HUD", "Utility", "View", "Board", "Skins", "Users", "Custom", "Packs", "Settings"};
    private static final String[][] MODULES = {
            {"Fullbright", "Zoom", "Stretched res", "Static FOV", "Invisible armor",
                    "Custom crosshair", "No hurt shake", "No view bobbing"},
            {"FPS", "FPS booster", "Coordinates", "Keystrokes", "Armor status", "Ping",
                    "CPS", "Speed", "Clock", "Day counter", "Memory", "Session time"},
            {"Toggle sprint", "Totem counter", "Name logo", "Anti leak", "Now playing"}};
    private static final Map<String, String> ABOUT = Map.ofEntries(
            Map.entry("Fullbright", "See in dark"), Map.entry("Zoom", "Hold C"),
            Map.entry("Static FOV", "Fixed view"),
            Map.entry("Stretched res", "Wide look"), Map.entry("Invisible armor", "Only for you"),
            Map.entry("Custom crosshair", "Your shape"), Map.entry("No hurt shake", "Steady view"),
            Map.entry("No view bobbing", "Steady walk"), Map.entry("FPS", "Frame rate"),
            Map.entry("FPS booster", "Number only"), Map.entry("Coordinates", "Your position"),
            Map.entry("Keystrokes", "WASD + mouse"), Map.entry("Armor status", "Durability"),
            Map.entry("Ping", "Server delay"), Map.entry("CPS", "Click speed"),
            Map.entry("Speed", "Blocks/sec"), Map.entry("Clock", "Real time"),
            Map.entry("Day counter", "World day"), Map.entry("Memory", "RAM in use"),
            Map.entry("Session time", "Time played"), Map.entry("Toggle sprint", "Auto sprint"),
            Map.entry("Totem counter", "Totems left"), Map.entry("Name logo", "Snowman tag"),
            Map.entry("Anti leak", "Hide XYZ"),
            Map.entry("Now playing", "Song name"));
    private static int tab;
    // Where the stretch slider was last drawn. Width 0 means it is not showing.
    private int sliderX;
    private int sliderY;
    private int sliderW;
    private boolean sliding;
    private int fovX;
    private int fovY;
    private int fovW;
    private boolean slidingFov;
    private record Slider(String key, int min, int max, int x, int y, int w) {}
    private final List<Slider> viewSliders = new ArrayList<>();
    private Slider dragged;
    private static int skinPage;
    private static int userPage;

    /** One clickable thing: position, size and what it does. */
    private record Button(int x, int y, int w, int h, Runnable action) {}

    private final List<Button> buttons = new ArrayList<>();

    private final Screen parent;

    public MenuScreen() {
        this(null);
    }

    public MenuScreen(Screen parent) {
        super(Component.literal("Snow Client"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Background.draw(g);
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
        sliderW = 0;
        fovW = 0;
        viewSliders.clear();
        float s = scale();
        int x = left();
        int y = top();
        g.pose().pushMatrix();
        g.pose().scale(s, s);

        Theme.oval(g, x, y, W, H, Theme.back(), 22);
        Theme.oval(g, x + 3, y + 3, 88, H - 6, 0x44000000, 20);

        // Snowman logo at double size.
        g.pose().pushMatrix();
        g.pose().translate(x + 8f, y + 7f);
        g.pose().scale(2f, 2f);
        g.drawString(font, Theme.logo(), 0, 0, 0xFFFFFFFF, false);
        g.pose().popMatrix();
        write(g, "Snow", x + 36, y + 13, Theme.accent());

        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(g, TABS[i], x + 6, y + 34 + i * 21, 80, 19, tab == i, () -> tab = index);
        }

        int cx = x + 98;
        int cy = y + 28;
        int cw = W - 106;
        write(g, TABS[tab], cx, y + 11, Theme.accent());
        write(g, Background.time(), x + W - 56, y + 11, 0xFFEAF6FF);
        if (tab < MODULES.length) {
            int col = (cw - 4) / 2;
            double mouseAtX = mouseX / scale();
            double mouseAtY = mouseY / scale();
            for (int i = 0; i < MODULES[tab].length; i++) {
                String name = MODULES[tab][i];
                int mx = cx + (i % 2) * (col + 4);
                int my = cy + (i / 2) * 31;
                boolean on = Config.on(name);
                boolean hover = mouseAtX >= mx && mouseAtX < mx + col && mouseAtY >= my && mouseAtY < my + 28;
                Theme.oval(g, mx, my, col, 28, hover ? 0xFF1B314A : 0xFF142538, 14);
                write(g, name, mx + 6, my + 5, Theme.text());
                write(g, ABOUT.getOrDefault(name, ""), mx + 6, my + 16, 0xFF9DB4C9);
                Toggle.draw(g, name, on, hover, mx + col - 22, my + 8);
                buttons.add(new Button(mx, my, col, 28, () -> Config.toggle(name)));
            }
            cy += (MODULES[tab].length + 1) / 2 * 31;
            if (tab == 0) {
                slider(g, cx, cy, (cw - 4) / 2);
                fovSlider(g, cx + (cw + 4) / 2, cy, (cw - 4) / 2);
                setting(g, "Sky", "sky", Theme.SKY_NAMES, cx, cy + 23, cw);
                setting(g, "Trail", "trail", Trails.NAMES, cx, cy + 46, cw);
            } else if (tab == 1) {
                if (minecraft.player != null) {
                    button(g, "Move armor status", cx, cy, cw, 20, false, () -> minecraft.setScreen(new HudEditScreen()));
                } else {
                    write(g, "Join a world to move armor status.", cx, cy + 6, 0xFF8FA9BD);
                }
            } else {
                write(g, "Anti leak hides your coordinates.", cx, cy + 4, 0xFF8FA9BD);
                write(g, "It does not hide the F3 screen.", cx, cy + 16, 0xFF8FA9BD);
            }
        } else if (TABS[tab].equals("Skins")) {
            skins(g, cx, cy, cw);
        } else if (TABS[tab].equals("Users")) {
            users(g, cx, cy, cw);
        } else if (TABS[tab].equals("View")) {
            viewSlider(g, "Size %", "viewSize", 50, 150, 100, cx, cy, cw);
            viewSlider(g, "Left / right", "viewX", -100, 100, 0, cx, cy + 25, cw);
            viewSlider(g, "Down / up", "viewY", -100, 100, 0, cx, cy + 50, cw);
            viewSlider(g, "Near / far", "viewZ", -100, 100, 0, cx, cy + 75, cw);
            viewSlider(g, "Swing speed %", "swingSpeed", 25, 300, 100, cx, cy + 100, cw);
            button(g, "Reset view", cx, cy + 130, cw, 20, false, () -> {
                Config.set("viewSize", "100");
                Config.set("viewX", "0");
                Config.set("viewY", "0");
                Config.set("viewZ", "0");
                Config.set("swingSpeed", "100");
            });
        } else if (TABS[tab].equals("Board")) {
            String[][] switches = {{"Custom style", "Custom board"}, {"Hide numbers", "Hide board numbers"},
                    {"Hide scoreboard", "Hide board"}};
            for (int i = 0; i < switches.length; i++) {
                String key = switches[i][1];
                button(g, switches[i][0], cx, cy + i * 23, cw, 20, false, () -> Config.toggle(key));
                Toggle.draw(g, key, Config.on(key), false, cx + cw - 24, cy + i * 23 + 4);
            }
            viewSlider(g, "Size %", "boardSize", 50, 150, 100, cx, cy + 75, cw);
            viewSlider(g, "Left / right", "boardX", 0, 100, 100, cx, cy + 100, cw);
            viewSlider(g, "Up / down", "boardY", 0, 100, 50, cx, cy + 125, cw);
            write(g, "Size, position and numbers need Custom style.", cx, cy + 152, 0xFF8FA9BD);
        } else if (TABS[tab].equals("Packs")) {
            write(g, "PvP packs: color gear and low fire.", cx, cy, 0xFFA9C1D4);
            boolean none = true;
            for (int i = 0; i < Packs.IDS.length; i++) {
                String id = Packs.IDS[i];
                boolean on = Packs.on(id);
                none &= !on;
                button(g, Packs.NAMES[i], cx, cy + 14 + i * 23, cw, 20, on, () -> Packs.select(id));
            }
            button(g, "No pack", cx, cy + 14 + 6 * 23, cw, 20, none, () -> Packs.select(""));
        } else if (TABS[tab].equals("Custom")) {
            setting(g, "Crosshair shape", "crosshair.shape", Theme.SHAPE_NAMES, cx, cy, cw);
            setting(g, "Crosshair color", "crosshair.color", Theme.ACCENT_NAMES, cx, cy + 23, cw);
            setting(g, "Crosshair size", "crosshair.size", Theme.CROSS_SIZE_NAMES, cx, cy + 46, cw);
            setting(g, "HUD text color", "hudtext.color", Theme.HUD_COLOR_NAMES, cx, cy + 69, cw);
            setting(g, "HUD text size", "hudtext.size", Theme.HUD_SIZE_NAMES, cx, cy + 92, cw);
            setting(g, "HUD background", "hudtext.back", Theme.HUD_BACK_NAMES, cx, cy + 115, cw);
            setting(g, "Screen tint", "tint", Theme.TINT_NAMES, cx, cy + 138, cw);
        } else {
            setting(g, "Accent color", "accent", Theme.ACCENT_NAMES, cx, cy, cw);
            setting(g, "Background", "background", Theme.BACK_NAMES, cx, cy + 23, cw);
            setting(g, "Text color", "text", Theme.TEXT_NAMES, cx, cy + 46, cw);
            setting(g, "Font", "font", Theme.FONT_NAMES, cx, cy + 69, cw);
            setting(g, "Corners", "corners", Theme.CORNER_NAMES, cx, cy + 92, cw);
            setting(g, "Menu size", "size", Theme.SIZE_NAMES, cx, cy + 115, cw);
            setting(g, "Opacity", "opacity", Theme.OPACITY_NAMES, cx, cy + 138, cw);
            setting(g, "Button look", "buttons", Toggle.STYLES, cx, cy + 161, cw);
            button(g, "Reset to default", cx, cy + 184, cw, 20, false, Config::reset);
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

    /** Players on this server. Click one to mark them as a Snow Client friend. */
    private void users(GuiGraphics g, int x, int y, int w) {
        write(g, "Click your Snow Client friends.", x, y, 0xFF8FA9BD);
        y += 14;
        List<String> names = new ArrayList<>();
        if (minecraft.getConnection() != null && minecraft.player != null) {
            String me = minecraft.player.getGameProfile().name();
            for (var info : minecraft.getConnection().getOnlinePlayers()) {
                String name = info.getProfile().name();
                if (!name.equals(me)) names.add(name);
            }
        }
        names.sort((a, b) -> Users.marked(a) != Users.marked(b)
                ? (Users.marked(a) ? -1 : 1) : a.compareToIgnoreCase(b));
        int pages = Math.max(1, (names.size() + 4) / 5);
        userPage %= pages;
        for (int i = userPage * 5; i < Math.min(names.size(), userPage * 5 + 5); i++) {
            String name = names.get(i);
            boolean marked = Users.marked(name);
            button(g, name, x, y, w, 20, marked, () -> Users.toggle(name));
            if (marked) g.drawString(font, Theme.logo(), x + w - 16, y + 6, 0xFFFFFFFF, false);
            y += 23;
        }
        if (names.isEmpty()) write(g, "No other players here.", x, y + 4, Theme.text());
        button(g, "Page " + (userPage + 1) + "/" + pages, x, top() + H - 26, w, 20, false, () -> userPage++);
    }

    private void setting(GuiGraphics g, String title, String key, String[] names, int x, int y, int w) {
        button(g, title + ": " + names[Config.get(key, names.length)], x, y, w, 20, false,
                () -> Config.next(key, names.length));
    }

    private void slider(GuiGraphics g, int x, int y, int w) {
        sliderX = x;
        sliderY = y;
        sliderW = w;
        int value = Theme.stretchPercent();
        int knob = x + (w - 6) * (value - Theme.STRETCH_MIN) / (Theme.STRETCH_MAX - Theme.STRETCH_MIN);
        Theme.oval(g, x, y, w, 20, 0xFF132233, 8);
        g.fill(x + 6, y + 17, Math.max(x + 6, knob + 3), y + 19, Theme.accent());
        g.fill(knob, y + 1, knob + 6, y + 19, Theme.accent());
        write(g, String.format("Stretch: %.2f", value / 100f), x + w / 2 - 36, y + 6, Theme.text());
    }

    private void viewSlider(GuiGraphics g, String title, String key, int min, int max, int fallback,
                            int x, int y, int w) {
        int value = Math.max(min, Math.min(max, Config.number(key, fallback)));
        int knob = x + (w - 6) * (value - min) / (max - min);
        Theme.oval(g, x, y, w, 20, 0xFF132233, 8);
        g.fill(x + 6, y + 17, Math.max(x + 6, knob + 3), y + 19, Theme.accent());
        g.fill(knob, y + 1, knob + 6, y + 19, Theme.accent());
        write(g, title + ": " + value, x + 10, y + 6, Theme.text());
        viewSliders.add(new Slider(key, min, max, x, y, w));
    }

    private void slideView(double mouseX) {
        double part = Math.max(0, Math.min(1, (mouseX - dragged.x() - 3) / (dragged.w() - 6)));
        int value = dragged.min() + (int) Math.round(part * (dragged.max() - dragged.min()));
        Config.set(dragged.key(), Integer.toString(value));
    }

    private void fovSlider(GuiGraphics g, int x, int y, int w) {
        fovX = x;
        fovY = y;
        fovW = w;
        int knob = x + (w - 6) * (Theme.fov() - 30) / 150;
        Theme.oval(g, x, y, w, 20, 0xFF132233, 8);
        g.fill(x + 6, y + 17, Math.max(x + 6, knob + 3), y + 19, Theme.accent());
        g.fill(knob, y + 1, knob + 6, y + 19, Theme.accent());
        write(g, "FOV: " + Theme.fov(), x + w / 2 - 22, y + 6, Theme.text());
    }

    private void slideFov(double mouseX) {
        double part = Math.max(0, Math.min(1, (mouseX - fovX - 3) / (fovW - 6)));
        int value = 30 + (int) Math.round(part * 150);
        if (value != Theme.fov()) Config.set("staticFov", Integer.toString(value));
    }

    private void slide(double mouseX) {
        double part = Math.max(0, Math.min(1, (mouseX - sliderX - 3) / (sliderW - 6)));
        int value = Theme.STRETCH_MIN + (int) Math.round(part * (Theme.STRETCH_MAX - Theme.STRETCH_MIN));
        if (value != Theme.stretchPercent()) Config.set("stretchPct", Integer.toString(value));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged != null) {
            slideView(event.x() / scale());
            return true;
        }
        if (slidingFov && fovW > 0) {
            slideFov(event.x() / scale());
            return true;
        }
        if (!sliding || sliderW == 0) return super.mouseDragged(event, dragX, dragY);
        slide(event.x() / scale());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        sliding = false;
        slidingFov = false;
        dragged = null;
        return super.mouseReleased(event);
    }

    private void button(GuiGraphics g, String text, int x, int y, int w, int h, boolean selected, Runnable action) {
        Theme.oval(g, x, y, w, h, selected ? Theme.accent() : 0xFF132233, h / 2);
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
            for (Slider s : viewSliders) {
                if (mx >= s.x() && mx < s.x() + s.w() && my >= s.y() && my < s.y() + 20) {
                    dragged = s;
                    slideView(mx);
                    return true;
                }
            }
            if (fovW > 0 && mx >= fovX && mx < fovX + fovW && my >= fovY && my < fovY + 20) {
                slidingFov = true;
                slideFov(mx);
                return true;
            }
            if (sliderW > 0 && mx >= sliderX && mx < sliderX + sliderW && my >= sliderY && my < sliderY + 20) {
                sliding = true;
                slide(mx);
                return true;
            }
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
