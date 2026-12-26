package playeresp.mixin;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import playeresp.Overlay;

@Mixin(Hud.class)
abstract class HudHook {
    @Inject(method="extractRenderState",at=@At("TAIL"))
    private void esp$overlay(GuiGraphicsExtractor g,CallbackInfo ci){
        playeresp.BlockTools.draw(g); Overlay.draw(g);
    }
}
