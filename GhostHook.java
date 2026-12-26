package playeresp.mixin;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import playeresp.BlockTools;
@Mixin(SlotWidget.class)
abstract class GhostHook {
    @Inject(method="extractWidgetRenderState",at=@At("TAIL"))
    private void esp$ghost(GuiGraphicsExtractor g,CallbackInfo ci){
        BlockTools.slot((SlotWidget)(Object)this,g);
    }
}
