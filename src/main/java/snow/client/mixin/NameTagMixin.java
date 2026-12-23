package snow.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Config;
import snow.client.Theme;

/** Shows your own name with the logo when you look at yourself in third person. */
@Mixin(EntityRenderer.class)
public class NameTagMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void snowclient$name(Entity entity, EntityRenderState state, float partialTick, CallbackInfo info) {
        Minecraft mc = Minecraft.getInstance();
        if (entity != mc.player || !Config.on("Name logo") || mc.options.hideGui
                || mc.options.getCameraType().isFirstPerson() || entity.isInvisible()) return;
        state.nameTag = Theme.logo().append(Component.literal(" ").append(entity.getDisplayName())
                .withStyle(s -> s.withFont(net.minecraft.network.chat.FontDescription.DEFAULT)));
        state.nameTagAttachment = entity.getAttachments()
                .getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
    }
}
