package wild.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wild.visuals.Config;
import wild.visuals.Hud;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void wild$crosshair(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        if (Config.i("crosshair") > 0 && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            Hud.crosshair(context);
            ci.cancel();
        }
    }
}
