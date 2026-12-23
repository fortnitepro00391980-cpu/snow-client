package snow.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class SnowClient implements ClientModInitializer {
    public static KeyMapping menuKey;
    private static KeyMapping zoomKey;

    private MobEffectInstance light;
    private Integer fovBeforeZoom;
    private boolean sprinting;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("snowclient", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.snowclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.snowclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("snowclient", "hud"), Hud::render);
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new MenuScreen());
        }
        zoom(mc);
        if (mc.player == null) return;
        fullbright(mc);
        sprint(mc);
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
