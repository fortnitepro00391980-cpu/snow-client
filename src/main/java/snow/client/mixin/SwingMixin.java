package snow.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snow.client.Config;

/** Changes how fast your arm swing looks. Attack timing stays the same. */
@Mixin(LivingEntity.class)
public class SwingMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
    private void snowclient$swing(CallbackInfoReturnable<Integer> info) {
        if ((Object) this != Minecraft.getInstance().player) return;
        int speed = Config.number("swingSpeed", 100);
        if (speed == 100) return;
        info.setReturnValue(Math.max(2, Math.round(info.getReturnValue() * 100f / Math.max(25, speed))));
    }
}
