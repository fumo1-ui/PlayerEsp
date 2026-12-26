package playeresp.mixin;
import playeresp.Menu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.*;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class Keys {
    @Inject(method="keyPress",at=@At("HEAD"),cancellable=true)
    private void esp$key(long window,int action,KeyEvent event,CallbackInfo ci){
        if(action==0 || event.repeat()) return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || (window!=0 && window!=mc.getWindow().handle())) return;
        if(event.key()==InputConstants.KEY_G && mc.gui.screen()==null && playeresp.Placement.active()){
            playeresp.Placement.exit();ci.cancel();return;
        }
        if(event.key()==InputConstants.KEY_F6 && mc.gui.screen()==null){playeresp.Motion.toggle();ci.cancel();return;} if(event.key()!=InputConstants.KEY_INSERT)return;
        if(mc.gui.screen() instanceof playeresp.GhostMenu ghost) ghost.onClose(); else if(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen inv) mc.gui.setScreen(new playeresp.GhostMenu(inv)); else if(mc.gui.screen() instanceof Menu menu) menu.onClose();
        else if(mc.gui.screen() instanceof playeresp.Motion || mc.gui.screen() instanceof playeresp.BlocksMenu) mc.gui.setScreen(null); else if(mc.gui.screen()==null) mc.gui.setScreen(new Menu());
        else return;
        ci.cancel();
    }
}
