package snow.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snow.client.Config;
import snow.client.Theme;

/** Stretches the 3D view sideways, like playing at a 4:3 resolution. Menus stay normal. */
@Mixin(GameRenderer.class)
public class StretchMixin {
    @Inject(method = "getProjectionMatrix(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), cancellable = true)
    private void snowclient$stretch(float fov, CallbackInfoReturnable<Matrix4f> info) {
        if (!Config.on("Stretched res")) return;
        var window = Minecraft.getInstance().getWindow();
        float real = window.getWidth() / (float) Math.max(1, window.getHeight());
        float factor = real / Theme.stretchAspect();
        if (factor <= 1f) return;
        info.setReturnValue(new Matrix4f().scaling(factor, 1f, 1f).mul(info.getReturnValue()));
    }
}
