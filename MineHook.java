package playeresp.mixin;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import playeresp.BlockTools;

@Mixin(Minecraft.class)
abstract class MineHook {
    @ModifyArg(method="handleKeybinds",at=@At(value="INVOKE",target="Lnet/minecraft/client/Minecraft;continueAttack(Z)V"),index=0)
    private boolean esp$mine(boolean held){
        return !playeresp.Placement.active() && (held || BlockTools.mine(Minecraft.getInstance()));
    }
    @Inject(method="startUseItem",at=@At("HEAD"),cancellable=true)
    private void esp$place(CallbackInfo ci){
        if(playeresp.Placement.active()){ci.cancel();playeresp.Placement.click(true);}
    }
    @Inject(method="startAttack",at=@At("HEAD"),cancellable=true)
    private void esp$remove(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci){
        if(playeresp.Placement.active()){ci.setReturnValue(false);playeresp.Placement.click(false);}
    }
    @Inject(method="pick(F)V",at=@At("TAIL")) private void esp$pick(float partial,CallbackInfo ci){playeresp.Motion.pick(partial);}
    @Inject(method="tick",at=@At("TAIL"))
    private void esp$scan(CallbackInfo ci){playeresp.Motion.check();BlockTools.tick(Minecraft.getInstance());}
}
