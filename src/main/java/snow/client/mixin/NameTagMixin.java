package snow.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Config;
import snow.client.Theme;
import snow.client.Users;

/** Adds the logo to your own name tag in third person and to marked friends. */
@Mixin(EntityRenderer.class)
public class NameTagMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void snowclient$name(Entity entity, EntityRenderState state, float partialTick, CallbackInfo info) {
        Minecraft mc = Minecraft.getInstance();
        if (!(entity instanceof Player player)) return;
        if (entity != mc.player) {
            // Friends marked in the Users tab: add the logo to the tag the game is already showing.
            if (state.nameTag != null && Users.marked(player.getGameProfile().name())) {
                state.nameTag = withLogo(state.nameTag);
            }
            return;
        }
        if (!Config.on("Name logo") || mc.options.hideGui
                || mc.options.getCameraType().isFirstPerson() || entity.isInvisible()) return;
        state.nameTag = withLogo(entity.getDisplayName());
        state.nameTagAttachment = entity.getAttachments()
                .getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
    }

    @org.spongepowered.asm.mixin.Unique
    private static Component withLogo(Component name) {
        return Theme.logo().append(Component.literal(" ").append(name)
                .withStyle(s -> s.withFont(net.minecraft.network.chat.FontDescription.DEFAULT)));
    }
}
