package snow.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The on-screen displays. */
public final class Hud {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Hud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        int y = 4;
        if (Config.on("FPS")) y = line(g, mc, "FPS: " + mc.getFps() * (Config.on("Fake 3x FPS") ? 3 : 1), y);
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
        g.drawString(mc.font, Theme.label(text), 4, y, Theme.accent(), true);
        return y + 11;
    }

    private static void key(GuiGraphics g, Minecraft mc, String name, KeyMapping key, int x, int y, int w) {
        boolean down = key.isDown();
        Theme.box(g, x, y, w, 20, down ? Theme.accent() : Theme.back());
        g.drawString(mc.font, Theme.label(name), x + (w - mc.font.width(Theme.label(name))) / 2, y + 6,
                down ? 0xFF000000 : Theme.text(), false);
    }
}
