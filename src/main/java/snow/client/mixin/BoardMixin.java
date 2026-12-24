package snow.client.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snow.client.Board;
import snow.client.Config;

/** Hides or replaces the normal sidebar scoreboard. */
@Mixin(Gui.class)
public class BoardMixin {
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void snowclient$board(GuiGraphics g, Objective objective, CallbackInfo info) {
        if (Config.on("Hide board")) {
            info.cancel();
        } else if (Config.on("Custom board")) {
            Board.draw(g, objective);
            info.cancel();
        }
    }
}
