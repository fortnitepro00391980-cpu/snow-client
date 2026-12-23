package snow.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snow.client.Theme;

/** Recolors the Overworld sky on your screen with the sky you picked. */
@Mixin(EnvironmentAttributeProbe.class)
public class SkyMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void snowclient$sky(EnvironmentAttribute<?> attribute, float delta,
                                CallbackInfoReturnable<Object> info) {
        int[] sky = Theme.sky();
        Minecraft mc = Minecraft.getInstance();
        if (sky == null || mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        if (attribute == EnvironmentAttributes.SKY_COLOR) {
            info.setReturnValue(0xFF000000 | sky[0]);
        } else if (attribute == EnvironmentAttributes.FOG_COLOR) {
            info.setReturnValue(0xFF000000 | sky[1]);
        } else if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) {
            info.setReturnValue(sky[2] / 100f);
        } else if (attribute == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) {
            info.setReturnValue(0);
        }
    }
}
