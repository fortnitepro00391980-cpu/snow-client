package snow.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

/** The on-screen displays. */
public final class Hud {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static final long STARTED = System.currentTimeMillis();
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftWasDown;
    private static boolean rightWasDown;

    private Hud() {}

    /** Records new presses and returns how many happened in the last second. */
    private static int clicks(Deque<Long> times, boolean down, boolean wasDown) {
        long now = System.currentTimeMillis();
        if (down && !wasDown) times.addLast(now);
        while (!times.isEmpty() && now - times.peekFirst() > 1000) times.removeFirst();
        return times.size();
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        if (Theme.tint() != 0) g.fill(0, 0, g.guiWidth(), g.guiHeight(), Theme.tint());
        if (Config.on("Custom crosshair") && mc.options.getCameraType().isFirstPerson() && mc.screen == null) {
            crosshair(g);
        }

        int y = 4;
        if (Config.on("FPS")) y = line(g, mc, "FPS: " + mc.getFps() * (Config.on("FPS booster") ? 3 : 1), y);
        if (Config.on("Coordinates") && Config.on("Anti leak")) {
            y = line(g, mc, "XYZ: hidden", y);
        } else if (Config.on("Coordinates")) {
            y = line(g, mc, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                    + mc.player.getBlockZ() + "  " + mc.player.getDirection().getName(), y);
        }
        if (Config.on("Totem counter")) {
            int totems = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.is(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
            }
            y = line(g, mc, "Totems: " + totems, y);
        }
        if (Config.on("Ping") && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, mc, "Ping: " + info.getLatency() + " ms", y);
        }
        boolean leftDown = mc.screen == null && mc.options.keyAttack.isDown();
        boolean rightDown = mc.screen == null && mc.options.keyUse.isDown();
        int left = clicks(LEFT, leftDown, leftWasDown);
        int right = clicks(RIGHT, rightDown, rightWasDown);
        leftWasDown = leftDown;
        rightWasDown = rightDown;
        if (Config.on("CPS")) y = line(g, mc, "CPS: " + left + " | " + right, y);
        if (Config.on("Speed")) {
            double moved = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo);
            y = line(g, mc, String.format("Speed: %.1f blocks/s", moved * 20), y);
        }
        if (Config.on("Clock")) {
            y = line(g, mc, "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a")), y);
        }
        if (Config.on("Day counter") && mc.level != null) {
            y = line(g, mc, "Day: " + (mc.level.getDayTime() / 24000L + 1), y);
        }
        if (Config.on("Memory")) {
            Runtime run = Runtime.getRuntime();
            long used = (run.totalMemory() - run.freeMemory()) / 1048576L;
            y = line(g, mc, "RAM: " + used + " / " + run.maxMemory() / 1048576L + " MB", y);
        }
        if (Config.on("Session time")) {
            long s = (System.currentTimeMillis() - STARTED) / 1000;
            y = line(g, mc, String.format("Session: %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), y);
        }
        if (Config.on("Now playing") && !NowPlaying.title().isEmpty()) {
            y = line(g, mc, "Now playing: " + NowPlaying.title(), y);
        }
        if (Config.on("Armor status") && !(mc.screen instanceof HudEditScreen)) {
            armor(g, mc, armorX(g), armorY(g), false);
        }
        if (Config.on("Keystrokes")) {
            int x = g.guiWidth() - 68;
            key(g, mc, "W", mc.options.keyUp, x + 22, 4, 20);
            key(g, mc, "A", mc.options.keyLeft, x, 26, 20);
            key(g, mc, "S", mc.options.keyDown, x + 22, 26, 20);
            key(g, mc, "D", mc.options.keyRight, x + 44, 26, 20);
            key(g, mc, "LMB", mc.options.keyAttack, x, 48, 31);
            key(g, mc, "RMB", mc.options.keyUse, x + 33, 48, 31);
            key(g, mc, "SPACE", mc.options.keyJump, x, 70, 64);
        }
    }

    public static final int ARMOR_W = 44;
    public static final int ARMOR_H = 72;

    public static int armorX(GuiGraphics g) {
        return Math.max(0, Math.min(Config.number("hud.armor.x", 4), g.guiWidth() - ARMOR_W));
    }

    public static int armorY(GuiGraphics g) {
        return Math.max(0, Math.min(Config.number("hud.armor.y", 60), g.guiHeight() - ARMOR_H));
    }

    /** Draws the armor column. With preview on, empty slots show a sample item. */
    public static void armor(GuiGraphics g, Minecraft mc, int x, int y, boolean preview) {
        ItemStack[] samples = {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
                new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
        for (int i = 0; i < ARMOR.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(ARMOR[i]);
            if (stack.isEmpty() && preview) stack = samples[i];
            if (stack.isEmpty()) continue;
            g.renderItem(stack, x, y);
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                g.drawString(mc.font, Theme.label(Integer.toString(left)), x + 20, y + 4, Theme.text(), true);
            }
            y += 18;
        }
    }

    private static int line(GuiGraphics g, Minecraft mc, String text, int y) {
        float size = Theme.hudSize();
        g.pose().pushMatrix();
        g.pose().translate(4f, (float) y);
        g.pose().scale(size, size);
        if (Config.get("hudtext.back", Theme.HUD_BACK_NAMES.length) == 1) {
            g.fill(-2, -2, mc.font.width(Theme.label(text)) + 2, 9, Theme.back());
        }
        g.drawString(mc.font, Theme.label(text), 0, 0, Theme.hudColor(), true);
        g.pose().popMatrix();
        return y + Math.round(12 * size);
    }

    /** Drawn over the middle of the normal crosshair. */
    private static void crosshair(GuiGraphics g) {
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;
        int r = Theme.crossSize();
        int color = Theme.crossColor();
        switch (Config.get("crosshair.shape", Theme.SHAPE_NAMES.length)) {
            case 0 -> {
                g.fill(x - r, y, x + r + 1, y + 1, color);
                g.fill(x, y - r, x + 1, y + r + 1, color);
            }
            case 1 -> g.fill(x - r / 3, y - r / 3, x + r / 3 + 1, y + r / 3 + 1, color);
            case 2 -> {
                g.fill(x - r, y - r, x + r + 1, y - r + 1, color);
                g.fill(x - r, y + r, x + r + 1, y + r + 1, color);
                g.fill(x - r, y - r, x - r + 1, y + r + 1, color);
                g.fill(x + r, y - r, x + r + 1, y + r + 1, color);
            }
            default -> {
                for (int i = -r; i <= r; i++) {
                    g.fill(x + i, y + i, x + i + 1, y + i + 1, color);
                    g.fill(x + i, y - i, x + i + 1, y - i + 1, color);
                }
            }
        }
    }

    private static void key(GuiGraphics g, Minecraft mc, String name, KeyMapping key, int x, int y, int w) {
        boolean down = key.isDown();
        Theme.box(g, x, y, w, 20, down ? Theme.accent() : Theme.back());
        g.drawString(mc.font, Theme.label(name), x + (w - mc.font.width(Theme.label(name))) / 2, y + 6,
                down ? 0xFF000000 : Theme.text(), false);
    }
}
