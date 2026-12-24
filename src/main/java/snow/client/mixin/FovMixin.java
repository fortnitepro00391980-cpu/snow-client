package snow.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snow.client.Config;
import snow.client.SnowClient;
import snow.client.Theme;

/** Keeps the field of view fixed, so sprinting and potions do not change it. */
@Mixin(GameRenderer.class)
public class FovMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void snowclient$staticFov(Camera camera, float delta, boolean useSetting,
                                      CallbackInfoReturnable<Float> info) {
        // useSetting is false for your hand, which keeps its normal view.
        if (!useSetting || !Config.on("Static FOV") || SnowClient.zooming()) return;
        // A true 180 degree view cannot be drawn, so the picture stops at 179.
        info.setReturnValue((float) Math.min(179, Theme.fov()));
    }
}
