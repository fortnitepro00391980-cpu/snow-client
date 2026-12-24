package snow.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

import java.util.function.Function;

public class SnowClient implements ClientModInitializer {
    public static KeyMapping menuKey;
    private static KeyMapping zoomKey;

    private MobEffectInstance light;
    private Integer fovBeforeZoom;
    private static boolean zooming;

    public static boolean zooming() { return zooming; }
    private boolean sprinting;

    @Override
    public void onInitializeClient() {
        Config.load();
        Packs.register();
        Trails.register();
        NowPlaying.register();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("snowclient", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.snowclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.snowclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        // A button and the V key open the menu from the home screen.
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (!(screen instanceof TitleScreen)) return;
            Screens.getButtons(screen).add(Button.builder(Component.literal("Snow menu"),
                    b -> mc.setScreen(new MenuScreen(screen))).bounds(6, 6, 80, 20).build());
            // Large clock in the top right corner.
            ScreenEvents.afterRender(screen).register((current, g, mouseX, mouseY, delta) -> {
                String time = Background.time();
                g.pose().pushMatrix();
                g.pose().translate(g.guiWidth() - 8f - mc.font.width(time) * 2, 8f);
                g.pose().scale(2f, 2f);
                g.drawString(mc.font, time, 0, 0, 0xFFFFFFFF, true);
                g.pose().popMatrix();
            });
            ScreenKeyboardEvents.afterKeyPress(screen).register((current, event) -> {
                if (menuKey.matches(event)) mc.setScreen(new MenuScreen(current));
            });
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("snowclient", "hud"), Hud::render);
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new MenuScreen(null));
        }
        zoom(mc);
        zooming = fovBeforeZoom != null;
        hold("No hurt shake", "saved.shake", mc.options.damageTiltStrength(), 0.0, Double::parseDouble);
        hold("No view bobbing", "saved.bob", mc.options.bobView(), false, Boolean::parseBoolean);
        if (mc.player == null) return;
        fullbright(mc);
        sprint(mc);
    }

    /** While a module is on, keeps a game option at a value, then puts your old one back. */
    private <T> void hold(String module, String key, OptionInstance<T> option, T value, Function<String, T> parse) {
        String saved = Config.text(key);
        if (Config.on(module) && saved.isEmpty()) {
            Config.set(key, String.valueOf(option.get()));
            option.set(value);
        } else if (!Config.on(module) && !saved.isEmpty()) {
            option.set(parse.apply(saved));
            Config.set(key, "");
        }
    }

    /** Hold the zoom key to lower the field of view, then put it back. */
    private void zoom(Minecraft mc) {
        boolean wanted = Config.on("Zoom") && mc.screen == null && zoomKey.isDown();
        if (wanted && fovBeforeZoom == null) {
            fovBeforeZoom = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!wanted && fovBeforeZoom != null) {
            mc.options.fov().set(fovBeforeZoom);
            fovBeforeZoom = null;
        }
    }

    /** Night vision that exists only on your screen. A real potion effect is left alone. */
    private void fullbright(Minecraft mc) {
        if (Config.on("Fullbright")) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                light = new MobEffectInstance(MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION, 0, false, false, false);
                mc.player.addEffect(light);
            }
        } else if (light != null) {
            if (mc.player.getEffect(MobEffects.NIGHT_VISION) == light) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
            }
            light = null;
        }
    }

    private void sprint(Minecraft mc) {
        boolean wanted = Config.on("Toggle sprint") && mc.screen == null && !mc.options.toggleSprint().get();
        if (wanted) {
            mc.options.keySprint.setDown(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.keySprint.setDown(false);
            sprinting = false;
        }
    }
}
