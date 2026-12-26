package playeresp.mixin;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Camera.class)
abstract class CamHook {
    @Shadow protected abstract void setPosition(Vec3 p);
    @Inject(method="alignWithEntity",at=@At("TAIL"))
    private void esp$cam(float partial,CallbackInfo ci){
        var p=playeresp.Motion.camera();if(p!=null)setPosition(p);
    }
}
