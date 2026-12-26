package playeresp.mixin;
import playeresp.Menu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class Render {
    @Inject(method="extractRenderState",at=@At("TAIL"))
    private void esp$draw(Entity entity,EntityRenderState state,float delta,CallbackInfo ci){
        var self=Minecraft.getInstance().player;
        if(!(entity instanceof Player p)||self==null||p==self||!Menu.on(0)||!Menu.inRange(self.distanceToSqr(p))) return;
        if(Menu.on(1)) state.outlineColor=Menu.color();
        if(Menu.on(2)) state.nameTag=null;
    }
}
