package snow.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Config;

/** Hides the armor drawn on your own character, on your screen only. */
@Mixin(HumanoidArmorLayer.class)
public class ArmorMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void snowclient$hide(PoseStack pose, SubmitNodeCollector collector, int light,
                                 HumanoidRenderState state, float yRot, float xRot, CallbackInfo info) {
        var player = Minecraft.getInstance().player;
        if (player != null && Config.on("Invisible armor")
                && state instanceof AvatarRenderState avatar && avatar.id == player.getId()) {
            info.cancel();
        }
    }
}
