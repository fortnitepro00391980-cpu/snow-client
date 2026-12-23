package snow.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Background;

/** Swaps the spinning panorama on the home screen for the snow photo. */
@Mixin(Screen.class)
public class TitleBackgroundMixin {
    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void snowclient$photo(GuiGraphics g, float delta, CallbackInfo info) {
        if ((Object) this instanceof TitleScreen) {
            Background.draw(g);
            info.cancel();
        }
    }
}
