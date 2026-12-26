package playeresp.mixin;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import playeresp.Menu;

@Mixin(LightmapRenderStateExtractor.class)
abstract class LightHook {
    @Inject(method="extract",at=@At("TAIL"))
    private void esp$light(LightmapRenderState state,float partial,CallbackInfo ci){
        if(state.needsUpdate && Menu.on(10)){
            state.ambientColor=LightmapRenderStateExtractor.WHITE;
            state.darknessEffectScale=0;
            state.bossOverlayWorldDarkening=0;
        }
    }
}
