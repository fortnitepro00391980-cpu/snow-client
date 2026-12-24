package snow.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Config;

/** Moves and resizes what you hold in first person. */
@Mixin(ItemInHandRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void snowclient$move(AbstractClientPlayer player, float delta, float pitch, InteractionHand hand,
                                 float swing, ItemStack item, float equip, PoseStack pose,
                                 SubmitNodeCollector collector, int light, CallbackInfo info) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1f : -1f;
        float size = Config.number("viewSize", 100) / 100f;
        pose.pushPose();
        pose.translate(side * Config.number("viewX", 0) / 200f,
                Config.number("viewY", 0) / 200f, -Config.number("viewZ", 0) / 200f);
        // Resize around where the item sits, not around your eyes.
        pose.translate(side * 0.56f, -0.52f, -0.72f);
        pose.scale(size, size, size);
        pose.translate(side * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void snowclient$restore(AbstractClientPlayer player, float delta, float pitch, InteractionHand hand,
                                    float swing, ItemStack item, float equip, PoseStack pose,
                                    SubmitNodeCollector collector, int light, CallbackInfo info) {
        pose.popPose();
    }
}
